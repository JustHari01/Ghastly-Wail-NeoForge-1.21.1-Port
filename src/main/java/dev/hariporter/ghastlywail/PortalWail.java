package dev.hariporter.ghastlywail;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

public final class PortalWail {
    private static final int MAX=21;
    private PortalWail(){}

    public static void onCommittedDeath(LivingEntity entity){
        if(entity.getType()!=EntityType.GHAST || !(entity instanceof Ghast ghast) || ghast.noPhysics
            || !(ghast.level() instanceof ServerLevel level))return;
        BlockPos anchor=((PortalContactRecord)ghast).ghastlyWail$lastPortal();
        if(anchor==null || !ghast.getBoundingBox().contains(Vec3.atCenterOf(anchor))
           || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !EventHooks.canEntityGrief(level,ghast))return;
        int convert=level.getGameRules().getInt(GhastlyWail.CONVERSION);
        if(convert<=0)return;
        int shatter=level.getGameRules().getInt(GhastlyWail.SHATTER);
        BlockState at=loaded(level,anchor);
        if(at==null||!at.is(Blocks.NETHER_PORTAL))return;
        var frame=completeFrame(level,anchor,at.getValue(NetherPortalBlock.AXIS));
        boolean changed=false;
        for(var p:frame){
            var block=loaded(level,p);
            if(block==null||!block.is(Blocks.OBSIDIAN)||!roll(convert,level.random))continue;
            if(roll(shatter,level.random)){
                if(level.destroyBlock(p,false,ghast)){
                    Block.popResource(level,p,new ItemStack(Items.CRYING_OBSIDIAN));
                    changed=true;
                }
            }else if(level.setBlockAndUpdate(p,Blocks.CRYING_OBSIDIAN.defaultBlockState())){
                changed=true;
            }
        }
        if(changed){
            var box=new AABB(ghast.getX(),ghast.getY(),ghast.getZ(),ghast.getX(),ghast.getY(),ghast.getZ()).inflate(10,5,10);
            for(var player:level.getEntitiesOfClass(ServerPlayer.class,box,p->!p.isSpectator())){
                GhastlyWail.CONVERTED.get().notifyNearby(player);
            }
        }
    }

    static boolean roll(int chance,RandomSource source){
        return chance>=100||(chance>0&&source.nextInt(100)<chance);
    }
    private static BlockState loaded(ServerLevel level,BlockPos pos){
        return level.isInWorldBounds(pos)&&level.hasChunkAt(pos)?level.getBlockState(pos):null;
    }
    private static boolean portal(BlockState s,Direction.Axis ax){
        return s!=null&&s.is(Blocks.NETHER_PORTAL)&&s.getValue(NetherPortalBlock.AXIS)==ax;
    }

    // Discover a loaded rectangle from the actual recorded collision, then validate its entire
    // interior and non-corner perimeter before editing. No world or chunk is loaded by this pass.
    private static List<BlockPos> completeFrame(ServerLevel level,BlockPos anchor,Direction.Axis axis){
        Direction along=axis==Direction.Axis.X?Direction.EAST:Direction.SOUTH;
        BlockPos bottom=anchor;
        for(int i=0;;i++){
            var candidate=below(level,bottom);
            if(candidate==null)return List.of();
            if(!portal(candidate,axis))break;
            if(i>=MAX-1)return List.of();
            bottom=bottom.below();
        }
        for(int i=0;;i++){
            var candidate=loaded(level,bottom.relative(along.getOpposite()));
            if(candidate==null)return List.of();
            if(!portal(candidate,axis))break;
            if(i>=MAX-1)return List.of();
            bottom=bottom.relative(along.getOpposite());
        }

        int width=span(level,bottom,along,axis);
        int height=span(level,bottom,Direction.UP,axis);
        if(width<2||height<3||width>MAX||height>MAX)return List.of();
        for(int x=0;x<width;x++)for(int y=0;y<height;y++){
            if(!portal(loaded(level,bottom.relative(along,x).above(y)),axis))return List.of();
        }
        List<BlockPos> actualObsidian=new ArrayList<>(2*(width+height+2));
        for(int x=-1;x<=width;x++)for(int y=-1;y<=height;y++){
            boolean vert=x==-1||x==width, horiz=y==-1||y==height;
            if(!(vert||horiz))continue;
            BlockPos p=bottom.relative(along,x).offset(0,y,0);
            BlockState rim=loaded(level,p);
            if(rim==null)return List.of();
            if(!(vert&&horiz)&&!rim.isPortalFrame(level,p))return List.of();
            if(rim.is(Blocks.OBSIDIAN))actualObsidian.add(p);
        }
        return actualObsidian;
    }
    private static BlockState below(ServerLevel l,BlockPos p){return loaded(l,p.below());}
    private static int span(ServerLevel level,BlockPos start,Direction toward,Direction.Axis axis){
        for(int i=0;i<=MAX;i++){
            var here=loaded(level,start.relative(toward,i));
            if(here==null)return -1;
            if(!portal(here,axis))return i;
        }
        return -1;
    }
}

