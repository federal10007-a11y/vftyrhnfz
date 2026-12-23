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
    static final String WORLD="SnowPost";
    static boolean plain;
    static void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),cmd);
    }
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static ServerPlayer join(String name) {
        var profile = new GameProfile(UUID.randomUUID(), name);
        var player = new ServerPlayer(server,server.overworld(),profile,ClientInformation.createDefault());
        player.connection = new ServerGamePacketListenerImpl(server,new Connection(PacketFlow.SERVERBOUND),
            player,CommonListenerCookie.createInitial(profile,false));
        registerPlayer.accept(player);
        server.overworld().addNewPlayer(player);
        
        return player;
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
        server = constructor.newInstance(Thread.currentThread(),storage,repository,stem,List.of(test),new BlockPos(0,64,24));
        check(server.initServer(),"loading archive");
        var level = server.overworld();
        // The headless entry point bypasses the client cache bootstrap.
        System.out.println("Before cache init, stone solid="+Blocks.STONE.defaultBlockState().isSolid());
        if(!Blocks.STONE.defaultBlockState().isSolid())
            for(var block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) for(var state : block.getStateDefinition().getPossibleStates()) state.initCache();
        check(Blocks.STONE.defaultBlockState().isSolid(),"block cache");
        int unstable=0;
        for(int x=-4;x<=3;x++)for(int z=-4;z<=3;z++)level.getChunk(x,z);
        for(var pos:BlockPos.betweenClosed(-54,63,-48,48,98,48)){
            var st=level.getBlockState(pos);
            if(st.getBlock() instanceof net.minecraft.world.level.block.WallSignBlock){
              var back=pos.immutable().relative(st.getValue(net.minecraft.world.level.block.WallSignBlock.FACING).getOpposite());
              System.out.println("SIGN "+pos+" "+level.getBlockState(back)+" solid="+level.getBlockState(back).isSolid()+" survives="+st.canSurvive(level,pos.immutable()));
            }
            if(!st.isAir()&&!st.canSurvive(level,pos)){
              if(unstable++<25)System.out.println("UNSTABLE "+pos.toShortString()+" "+st);
            }
        }
        System.out.println("UNSTABLE total "+unstable);
        var p=join("Test");
        p.teleportTo(.5,64,24.5);
        check(level.noCollision(p),"spawn");
        for(int x=6;x<=8;x++){
          p.teleportTo(x+.5,64,-19.5);p.setOnGround(true);
          for(int i=0;i<55;i++) p.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.13,-.155));
          System.out.println("Stair top "+p.position());
          check(p.getY()>=70 && p.getZ()<-26,"stairs up");
          for(int i=0;i<61;i++) p.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-.22,.145));
          check(p.getY()==64 && p.getZ()>-21,"stairs down");
        }
        var letters=level.getBlockEntity(new BlockPos(-4,65,-13));
        check(letters instanceof net.minecraft.world.level.block.entity.SignBlockEntity s && s.getFrontText().getMessage(1,false).getString().contains("Морозу"),"sign text");
        System.out.println("PASS sign text");
        check(unstable==0,"Unsupported blocks");
        System.out.println("PASS winter");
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







