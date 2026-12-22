import java.util.*;
public class IntervalIndexTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args) {
        var rng=new Random(71);
        var rows=new ArrayList<IntervalIndex.Interval<Integer>>();
        for(int i=0;i<1000;i++){long s=rng.nextInt(2000)-1000;rows.add(new IntervalIndex.Interval<>(s,s+1+rng.nextInt(40),i));}
        var index=new IntervalIndex<>(rows);
        for(int i=0;i<500;i++){
            long s=rng.nextInt(2200)-1100,e=s+1+rng.nextInt(100);
            var expected=new HashSet<>(rows.stream().filter(r->r.start()<e&&s<r.end()).toList());
            check(expected.equals(new HashSet<>(index.query(s,e))));
        }
        var edge=new IntervalIndex<>(List.of(new IntervalIndex.Interval<>(0,10,"a"),new IntervalIndex.Interval<>(10,20,"b")));
        check(edge.query(10,11).size()==1 && edge.query(10,11).get(0).value().equals("b"));
        check(new IntervalIndex<Integer>(List.of()).query(0,1).isEmpty());
        System.out.println("IntervalIndexTest OK; 500 queries against linear scan");
    }
}
