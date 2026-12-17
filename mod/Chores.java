package farm;

/** A private board per farmer and task. Only the server advances it. */
public final class Chores {
    public static final String[] HELP={
        "Перетащи три тюка в кузов","Тяни подсвеченную ручку вниз",
        "Проведи ножницами по всей шерсти","Перетащи нужный корм к поросёнку",
        "Собери четыре яйца из гнёзд","Кликай по колёсам, направь все стрелки вверх",
        "Срежь четыре золотых колоса","Собери овощи по списку сверху вниз",
        "Перетащи полено на пень, нажми на него"};
    public static int seed(int order,int id,int round){return Math.floorMod(17*round+order*31+id*43,997);}
    public static int cell(int seed,int index){return Math.floorMod(index*(seed%2==0?5:7)+seed,12);}
    public static int food(int seed,int step){return Math.floorMod(seed+step*(1+seed%2)+step/3,3);}
    public static int angle(int seed,int state,int i){return (1+(seed/(1+3*i))%3+(state>>(i*2)&3))%4;}
    static int kind(int id){return id==9?0:id==10?5:id;}
    public static int total(int id){return switch(kind(id)){case 0,5->3;case 2,8->6;default->4;};}
    public static int progress(int id,int seed,int state){
        return switch(kind(id)){
            case 0,2,4,6,7->Integer.bitCount(state);
            case 5->(angle(seed,state,0)==0?1:0)+(angle(seed,state,1)==0?1:0)+(angle(seed,state,2)==0?1:0);
            default->state;
        };
    }
    public static int advance(int id,int seed,int state,int index){
        if(index<0||index>=12||progress(id,seed,state)>=total(id))return state;
        int bit=1<<index;
        return switch(kind(id)){
            case 0 -> index<3?state|bit:state;
            case 1 -> index==((seed+state)&1)?state+1:state;
            case 2 -> index<6?state|bit:state;
            case 3 -> index==food(seed,state)?state+1:state;
            case 4,6 -> cell(seed,index)<4?state|bit:state;
            case 5 -> {
                if(index>2||angle(seed,state,index)==0)yield state;
                int shift=index*2;
                yield (state&~(3<<shift))|((((state>>shift)+1)&3)<<shift);
            }
            case 7 -> cell(seed,index)%3==food(seed,Integer.bitCount(state))?state|bit:state;
            case 8 -> index==(state%2==0?state/2:3)?state+1:state;
            default -> state;
        };
    }
    // Include the board state so a delayed click cannot be applied twice.
    public static int message(int slot,int state,int index){return 1+index+16*(state+4096*slot);}
}
