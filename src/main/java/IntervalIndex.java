import java.util.*;

/** Immutable index for half-open ranges [start, end). */
public final class IntervalIndex<T> {
    public record Interval<T>(long start, long end, T value) {
        public Interval { if (start >= end) throw new IllegalArgumentException("empty or reversed interval"); }
        boolean overlaps(long from,long to) { return start < to && from < end; }
    }
    private static final class Node<T> {
        final Interval<T> interval;
        final Node<T> left,right;
        final long maxEnd;
        Node(Interval<T> interval,Node<T> left,Node<T> right) {
            this.interval=interval; this.left=left; this.right=right;
            maxEnd=Math.max(interval.end(), Math.max(left==null?Long.MIN_VALUE:left.maxEnd,
                right==null?Long.MIN_VALUE:right.maxEnd));
        }
    }
    private final Node<T> root;
    public IntervalIndex(Collection<Interval<T>> intervals) {
        var sorted=new ArrayList<>(intervals);
        sorted.sort(Comparator.comparingLong(Interval<T>::start).thenComparingLong(Interval<T>::end));
        root=build(sorted,0,sorted.size());
    }
    private Node<T> build(List<Interval<T>> rows,int lo,int hi) {
        if(lo>=hi)return null;
        int mid=lo+(hi-lo)/2;
        return new Node<>(rows.get(mid),build(rows,lo,mid),build(rows,mid+1,hi));
    }
    public List<Interval<T>> query(long from,long to) {
        if(from>=to)throw new IllegalArgumentException("empty or reversed query");
        var result=new ArrayList<Interval<T>>();
        query(root,from,to,result);
        return List.copyOf(result);
    }
    private void query(Node<T> n,long from,long to,List<Interval<T>> result) {
        if(n==null||n.maxEnd<=from)return;
        query(n.left,from,to,result);
        if(n.interval.overlaps(from,to))result.add(n.interval);
        if(n.interval.start()<to)query(n.right,from,to,result);
    }
    public static void main(String[] args) {
        var index=new IntervalIndex<>(List.of(new Interval<>(8,12,"backup"),
            new Interval<>(11,15,"import"),new Interval<>(15,18,"export")));
        System.out.println("Conflicts with [12,15): "+index.query(12,15));
    }
}
