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
    static final String WORLD="Farm-Winter-0.9.0";
    static boolean plain;
    static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static Runnable contactTick=()->{};
    static void tick(int count) {
        for (int i=0; i<count; i++){server.getFunctions().tick();if(score("phase")==2)contactTick.run();}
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
    static java.util.function.Consumer<ServerPlayer> syncAction=p->{};
    static Runnable verifyBreeds=()->{};
    static Runnable verifyCapture=()->{};
    static Runnable verifyEconomy=()->{};
    static Runnable settle=()->{};
    static Runnable verifyMod=()->{};
    static java.util.function.BiConsumer<ServerPlayer,Integer> verifyHealth=(p,h)->{};
    static void verifyStairs(ServerPlayer p){
        var level=server.overworld();
        level.getChunk(1,-4);level.getChunk(1,-3);level.getChunk(2,-4);level.getChunk(2,-3);
        p.teleportTo(7.5,64,-19.5);
        p.setOnGround(true);
        for(int i=0;i<55;i++)p.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.13,-.155));
        check(p.getY()>69.8&&p.getZ()<-26,"walk upstairs with collision on: "+p.position());
        for(int i=0;i<61;i++)p.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.22,.145));
        check(p.getY()<64.2&&p.getZ()>-21,"walk downstairs with collision on: "+p.position());
        System.out.println("PASS: house staircase walked in both directions with vanilla collision");
    }
    static void tests() {
        var host=join("Host");
        var world = server.overworld();
        for(var j:farm.FarmRound.JOBS){
            var anchor=new BlockPos(j.x(),64,j.z());
            var block=world.getBlockState(anchor);
            check(block.getBlock().toString().contains("terracotta"),"station missing "+j.name());
            check(world.getBlockEntity(anchor.above(2)) instanceof net.minecraft.world.level.block.entity.SignBlockEntity,"sign missing "+j.name());
            for(int dx=-1;dx<=1;dx++)for(int dz=1;dz<=3;dz++){
                host.teleportTo(j.x()+.5+dx,64,j.z()+.5+dz);
                check(world.noCollision(host),"blocked approach "+j.name());
                if(dx==0||dz<3)check(host.distanceToSqr(j.x()+.5,64,j.z()+.5)<=10.24,"interaction range "+j.name());
                var aim=new net.minecraft.world.phys.Vec3(j.x()+.5,64.65,j.z()+.5);
                var hit=world.clip(new net.minecraft.world.level.ClipContext(host.getEyePosition(),aim,net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,host));
                check(hit.getBlockPos().equals(anchor),"blocked view "+j.name()+" "+hit.getBlockPos());
            }
        }
        System.out.println("PASS 11 station signs, 99 collision and visibility checks");
        verifyStairs(host);
        host.teleportTo(-4.5,68,1115.5);
        tick(45);
        check(score("phase")==0 && score("hold")==0,"green rejects one player");
        host.teleportTo(.5,68,1115.5);
        tick(1);
        check(server.getScoreboard().getPlayerScoreInfo(host,server.getScoreboard().getObjective("disguise")).value()==1,"preview sheep");
        host.teleportTo(-5.5,68,1121.5);
        tick(40);
        check(score("mode")==3 && count("beast")==1 && score("phase")==1,"solo monster");
        host.teleportTo(10.5,64,16.5);
        command("execute as @a[tag=beast] run trigger awaken set 1");tick(1);
        check(score("phase")==2 && score("clock")==1800,"solo monster V off pad");
        host.teleportTo(.5,64,16.5);tick(1);
        check(score("phase")==3 && score("result")==2,"scarecrow win");
        tick(120);settle.run();
        host.teleportTo(5.5,68,1115.5);tick(40);
        check(score("mode")==2 && count("farmer")==1,"solo farmer");
        command("execute as @a[tag=farmer] run trigger awaken set 1");tick(1);
        check(score("phase")==2 && score("clock")==1800,"V solo night");
        command("execute as @a[tag=farmer] run trigger coverkey set 1");
        syncAction.accept(host);
        check(host.getTags().contains("sheltered"),"solo X from spawn");
        tick(1);
        command("execute as @a[tag=farmer] run trigger coverkey set 1");
        syncAction.accept(host);
        check(!host.getTags().contains("sheltered"),"X exits early");
        command("scoreboard players set #clock farm 1");tick(1);
        check(score("result")==1,"practice sunrise");
        tick(120);settle.run();
        System.out.println("PASS: preview, solo monster, solo V and X hide/exit");
        host.teleportTo(-4.5,68,1115.5);
        join("Guest");
        tick(38); // join() already advanced the first tick
        check(score("phase")==0,"countdown");
        tick(1);
        check(score("phase")==1 && score("mode")==1 && score("solo")==0,"classic day hold="+score("hold")+" mode="+score("mode"));
        check(count("beast")==1 && count("farmer")==1,"roles");
        long herd=0;
        for(var e:server.overworld().getAllEntities()) if(e.isAlive() && e.getTags().contains("herd")) herd++;

        check(herd==31 && score("max")==10,"herd "+herd);
        var farmer=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("farmer")).findFirst().orElseThrow();
        var beast=server.getPlayerList().getPlayers().stream().filter(p->p.getTags().contains("beast")).findFirst().orElseThrow();
        command("scoreboard players set @a[tag=beast] breed 1");
        verifyMod.run();
        var board=server.getScoreboard();
        java.util.function.IntSupplier charges=()->board.getPlayerScoreInfo(farmer,board.getObjective("flash")).value();
        Runnable inspect=()->{command("execute as @a[tag=farmer] run trigger power set 3");check(board.getPlayerScoreInfo(farmer,board.getObjective("power")).value()==3,"power trigger");syncAction.accept(farmer);tick(1);};
        farmer.teleportTo(.5,64,16.5);farmer.setYRot(0);farmer.yHeadRot=0;farmer.setXRot(12);
        command("scoreboard players set @a[tag=beast] disguise 2");
        command("execute as @a[tag=beast] run function farm:mask/apply");
        beast.teleportTo(.5,64,12.5);
        command("summon pig 0.5 64 20.5 {Tags:[\"herd\",\"suspect\",\"probe\"]}");
        inspect.run();
        check(charges.getAsInt()==2,"one click, left="+charges.getAsInt()+" phase="+score("phase")+" spectator="+farmer.isSpectator());
        boolean gone=false;
        for(var e:server.overworld().getAllEntities())if(e.getTags().contains("probe"))gone=e.getTags().contains("farm_vanish");
        check(gone,"normal animal removed");
        tick(10);
        command("setblock 0 65 14 stone");farmer.setYRot(180);farmer.yHeadRot=180;farmer.setXRot(4);
        command("execute as @a[tag=farmer] run trigger power set 4");syncAction.accept(farmer);tick(1);
        check(board.getPlayerScoreInfo(farmer,board.getObjective("dye")).value()==5,"wall blocks mark");
        command("setblock 0 65 14 air");farmer.setYRot(0);farmer.yHeadRot=0;farmer.setXRot(12);inspect.run();
        check(charges.getAsInt()==1 && score("phase")==1,"miss facing away");
        tick(10); farmer.setYRot(180);farmer.yHeadRot=180;
        command("execute as @a[tag=farmer] run trigger power set 4");syncAction.accept(farmer);tick(7);
        check(board.getPlayerScoreInfo(beast,board.getObjective("painted")).value()>0,"painted animal");
        var start=beast.position();
        inspect.run();
        check(start.distanceTo(beast.position())<.01 && farmer.getZ()==16.5,"in-place reveal");
        check(charges.getAsInt()==5 && score("phase")==2 && score("reason")==3,"fresh night pool");
        command("tp @a[tag=farmer] @a[tag=beast,limit=1]");
        java.util.function.IntSupplier hp=()->board.getPlayerScoreInfo(farmer,board.getObjective("lives")).value();
        check(hp.getAsInt()==24,"safe during reveal");
        verifyHealth.accept(beast,12);
        tick(39);
        check(hp.getAsInt()==17,"first touch");
        verifyHealth.accept(farmer,17);
        tick(39);
        check(hp.getAsInt()==17,"hit grace");
        tick(1);
        check(hp.getAsInt()==10,"second touch");
        verifyHealth.accept(farmer,10);
        tick(81);
        check(score("phase")==3 && score("result")==2,"monster wins");
        tick(120);settle.run();
        check(score("phase")==0,"back to lobby");
        check(farmer.getInventory().getItem(0).isEmpty(),"gear cleanup");
        host.teleportTo(-4.5,68,1115.5);
        tick(40);
        check(score("phase")==1 && count("beast")==1 && count("farmer")==1,"restart");
        command("scoreboard players set @a[tag=beast] breed 1");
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
        check(board.getPlayerScoreInfo(defender,board.getObjective("flash")).value()==5,"Shift must never spend a charge");
        command("execute as @a[tag=farmer] run trigger power set 3");syncAction.accept(defender);
        check(board.getPlayerScoreInfo(defender,board.getObjective("flash")).value()==4,"night click");
        check(pos.distanceTo(target.position())<.01 && board.getPlayerScoreInfo(target,board.getObjective("lives")).value()==4,"flash damage in place");
        verifyHealth.accept(target,4);
        command("scoreboard players set #clock farm 1");
        tick(1);
        check(score("phase")==3 && score("result")==1,"farmer wins");
        tick(120);settle.run();
        verifyBreeds.run();
        for(int n=3;n<=7;n++){
            join("Player"+n);
            host.teleportTo(-4.5,68,1115.5);
            tick(40);
            int k=n==7?2:1;
            check(score("phase")==1 && count("beast")==k && count("farmer")==n-k,"roles "+n);
            int animals=0;
            for(var e:server.overworld().getAllEntities())if(e.isAlive() && e.getTags().contains("herd"))animals++;
            check(animals+k==32+8*(n-3),"herd at "+n+": "+animals);
            verifyEconomy.run();
            if(n==7)verifyCapture.run();
            command("function farm:finish");
            tick(120);settle.run();
        }
        join("Extra");
        host.teleportTo(-4.5,68,1115.5);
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
        server = constructor.newInstance(Thread.currentThread(),storage,repository,stem,List.of(test),new BlockPos(0,68,1121));
        check(server.initServer(),"loading archive");
        var level = server.overworld();
        check(level.getBlockState(new BlockPos(0,67,1121)).is(Blocks.OAK_PLANKS),"lobby floor");
        check(level.getBlockState(new BlockPos(-46,63,-41)).is(Blocks.SPRUCE_PLANKS),"barn");
        check(level.getBlockState(new BlockPos(79,78,-4)).is(Blocks.GOLD_BLOCK),"windmill");
        check(level.getBlockState(new BlockPos(-104,65,0)).is(Blocks.BARRIER),"boundary");
        tick(1);
        for(int x=-7;x<=6;x++) for(int z=-5;z<=4;z++) level.getChunk(x,z);
        for(int step=0;step<80;step++){
            level.getChunkSource().tick(()->true,false);
            while(level.getChunkSource().pollTask()){}
            if(step>8 && level.isPositionEntityTicking(new BlockPos(-99,64,-68)) && level.isPositionEntityTicking(new BlockPos(95,64,69))) break;
            Thread.sleep(8);
        }
        System.out.println("CHUNKS "+level.getForcedChunks().size()+" "+level.isPositionEntityTicking(new BlockPos(-91,64,-42))+" "+level.isPositionEntityTicking(new BlockPos(88,64,58)));
        tick(100);
        if(!Blocks.STONE.defaultBlockState().isSolid())
            for(var block:net.minecraft.core.registries.BuiltInRegistries.BLOCK)
                for(var state:block.getStateDefinition().getPossibleStates())state.initCache();
        check(Blocks.STONE.defaultBlockState().isSolid(),"block cache");
        int invalid = 0;
        java.util.Map<String,Integer> counts=new java.util.TreeMap<>();
        for(int[] box:new int[][]{{-104,63,-76,104,93,76},{-13,64,1105,13,92,1128}}){
            for(var pos:BlockPos.betweenClosed(box[0],box[1],box[2],box[3],box[4],box[5])) {
                var st=level.getBlockState(pos);
                if(st.isAir() || st.canSurvive(level,pos))continue;
                if(invalid++<40)System.out.println("UNSTABLE "+pos.toShortString()+" "+st);
                counts.merge(st.getBlock().toString(),1,Integer::sum);
            }
        }
        System.out.println("AUDIT invalid="+invalid+" "+counts);
        check(invalid==0,"unsupported decorations");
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



