import java.nio.file.*;
import java.util.*;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.WorldStem;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.nbt.*;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.*;
import net.minecraft.server.network.*;
import net.minecraft.world.scores.ScoreHolder;
import com.mojang.authlib.GameProfile;

public class DuoTest {
    static GameTestServer server;
    static java.util.function.Consumer<ServerPlayer> registerPlayer =
        player -> server.getPlayerList().getPlayers().add(player);
    static final String WORLD="Farm-0.2.3.3";
    static boolean plain;
    static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static void tick(int count) {
        for (int i=0; i<count; i++) server.getFunctions().tick();
    }
    static int score(String key) {
        var board = server.getScoreboard();
        return board.getPlayerScoreInfo(ScoreHolder.forNameOnly("#"+key), board.getObjective("farm")).value();
    }
    static ServerPlayer join(String name) {
        var profile = new GameProfile(UUID.randomUUID(), name);
        var player = new ServerPlayer(server,server.overworld(),profile,ClientInformation.createDefault());
        player.connection = new ServerGamePacketListenerImpl(server,new Connection(PacketFlow.SERVERBOUND),
            player,CommonListenerCookie.createInitial(profile,false));
        registerPlayer.accept(player);
        server.overworld().addNewPlayer(player);
        tick(1);
        return player;
    }
    static Runnable verifyMod=()->{};
    static java.util.function.BiConsumer<ServerPlayer,Integer> verifyHealth=(p,h)->{};
    static void tests() {
        var host=join("Host");
        host.teleportTo(-4.5,68,31.5);
        tick(45);
        check(score("phase")==0 && score("hold")==0,"green rejects one player");
        join("Guest");
        tick(38); // join() already advanced the first tick
        check(score("phase")==0,"countdown");
        tick(1);
        check(score("phase")==1 && score("mode")==1 && score("solo")==0,"classic day");
        check(count("beast")==1 && count("farmer")==1,"roles");
        long herd=0;
        for(var e:server.overworld().getAllEntities()) if(e.isAlive() && e.getTags().contains("herd")) herd++;
        check(herd==31 && score("max")==10,"herd "+herd);
        var farmer=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("farmer")).findFirst().orElseThrow();
        var beast=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("beast")).findFirst().orElseThrow();
        verifyMod.run();
        var board=server.getScoreboard();
        java.util.function.IntSupplier charges=()->board.getPlayerScoreInfo(farmer,board.getObjective("flash")).value();
        Runnable inspect=()->{command("execute as @a[tag=farmer] run trigger inspect");tick(1);};
        command("tp @a[tag=farmer] @e[tag=herd,limit=1]");
        inspect.run();
        check(charges.getAsInt()==2,"first check");
        inspect.run();
        check(charges.getAsInt()==1,"same animal next tick costs one charge");
        command("tp @a[tag=farmer] @a[tag=beast,limit=1]");
        var start=beast.position();
        inspect.run();
        check(start.distanceTo(beast.position())<.01 && start.distanceTo(farmer.position())<.01,"in-place reveal");
        check(charges.getAsInt()==0 && score("phase")==2 && score("reason")==3,"inspection starts night");
        java.util.function.IntSupplier hp=()->board.getPlayerScoreInfo(farmer,board.getObjective("lives")).value();
        check(hp.getAsInt()==20,"safe during reveal");
        verifyHealth.accept(beast,12);
        tick(39);
        check(hp.getAsInt()==13,"first touch");
        verifyHealth.accept(farmer,13);
        tick(39);
        check(hp.getAsInt()==13,"hit grace");
        tick(1);
        check(hp.getAsInt()==6,"second touch");
        verifyHealth.accept(farmer,6);
        tick(40);
        check(score("phase")==3 && score("result")==2,"monster wins");
        tick(120);
        check(score("phase")==0,"back to lobby");
        host.teleportTo(-4.5,68,31.5);
        tick(40);
        check(score("phase")==1 && count("beast")==1 && count("farmer")==1,"restart");
        command("scoreboard players set #clock farm 1");
        tick(1);
        check(score("phase")==2 && score("reason")==1,"night by timer");
        var target=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("beast")).findFirst().orElseThrow();
        var pos=target.position();
        command("tp @a[tag=farmer] @a[tag=beast,limit=1]");
        var defender=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("farmer")).findFirst().orElseThrow();
        defender.setShiftKeyDown(true);
        defender.setPose(net.minecraft.world.entity.Pose.CROUCHING);
        tick(1);
        defender.setShiftKeyDown(false);
        defender.setPose(net.minecraft.world.entity.Pose.STANDING);
        check(board.getPlayerScoreInfo(defender,board.getObjective("flash")).value()==2,"Shift used one charge");
        check(pos.distanceTo(target.position())<.01 && board.getPlayerScoreInfo(target,board.getObjective("lives")).value()==4,"flash damage in place");
        verifyHealth.accept(target,4);
        command("scoreboard players set #clock farm 1");
        tick(1);
        check(score("phase")==3 && score("result")==1,"farmer wins");
        tick(120);
        for(int n=3;n<=7;n++){
            join("Player"+n);
            host.teleportTo(-4.5,68,31.5);
            tick(40);
            int k=n==7?2:1;
            check(score("phase")==1 && count("beast")==k && count("farmer")==n-k,"roles "+n);
            command("function farm:finish");
            tick(120);
        }
        join("Extra");
        host.teleportTo(-4.5,68,31.5);
        tick(41);
        check(score("phase")==0,"reject 8");
        System.out.println("PASS: classic lobby 1..8, duo reveal, both wins and restart");
    }
    static long count(String tag) {
        return server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains(tag)).count();
    }
    static void verifyArchive(TestFunction test, Path root) throws Exception {
        var storage = LevelStorageSource.createDefault(root).createAccess(WORLD);
        var repository = ServerPacksSource.createPackRepository(storage);
        var tag = storage.getDataTag();
        var config = new WorldLoader.PackConfig(repository,LevelStorageSource.readDataConfig(tag),false,false);
        var init = new WorldLoader.InitConfig(config, Commands.CommandSelection.INTEGRATED,2);
        WorldStem stem = WorldLoader.load(init, context -> {
            var dimensions = context.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM);
            var level = LevelStorageSource.getLevelDataAndDimensions(tag,context.dataConfiguration(),
                dimensions,context.datapackWorldgen());
            return new WorldLoader.DataLoadOutput<>(level.worldData(),level.dimensions().dimensionsRegistryAccess());
        }, WorldStem::new, net.minecraft.Util.backgroundExecutor(), Runnable::run).get();
        // The public test factory generates a fresh world. Supply the saved world instead.
        var constructor = GameTestServer.class.getDeclaredConstructor(Thread.class,
            LevelStorageSource.LevelStorageAccess.class, net.minecraft.server.packs.repository.PackRepository.class,
            WorldStem.class, Collection.class, BlockPos.class);
        constructor.setAccessible(true);
        server = constructor.newInstance(Thread.currentThread(),storage,repository,stem,List.of(test),new BlockPos(0,68,37));
        check(server.initServer(),"loading archive");
        var level = server.overworld();
        check(level.getBlockState(new BlockPos(0,67,37)).is(Blocks.OAK_PLANKS),"lobby floor");
        check(level.getBlockState(new BlockPos(-17,70,-8)).is(Blocks.SHROOMLIGHT),"barn");
        check(level.getBlockState(new BlockPos(18,71,-9)).is(Blocks.SHROOMLIGHT),"windmill");
        check(level.getBlockState(new BlockPos(-34,65,0)).is(Blocks.BARRIER),"boundary");
        tick(1);
        for(int x=-3;x<=2;x++) for(int z=-2;z<=2;z++) level.getChunk(x,z);
        level.getChunkSource().tick(()->true,false);
        tests();
        server.stopServer();
    }
    public static void main(String[] args) throws Exception {
        Thread.setDefaultUncaughtExceptionHandler((thread,error) -> {
            error.printStackTrace();
            System.exit(1);
        });
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var storage = LevelStorageSource.createDefault(Path.of(".")).createAccess("Farm");
        var test = new TestFunction("farm", "farm", "farm", 1, 0, true, helper -> {});
        if(args.length>0) {
            storage.close();
            plain=args[0].equals("plain");
            Path root=Path.of(args[0]);
            verifyArchive(test,root);
            Files.createFile(root.resolve("passed"));
            System.exit(0);
        }
    }
}
