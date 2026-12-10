package gestor;

import java.time.LocalDate;
import java.util.*;

public class DataStructures {
    public static PriorityQueue<Task> priorityQueue(Collection<Task> tasks) {
        PriorityQueue<Task> q = new PriorityQueue<>(Comparator.comparingInt(Task::getPriority).reversed().thenComparing(Task::getDueDate));
        for (Task t : tasks) if (!t.isCompleted()) q.add(t);
        return q;
    }
    public static List<Task> sortedByDate(Collection<Task> tasks) {
        List<Task> result = new ArrayList<>(tasks);
        result.sort(Comparator.comparing(Task::getDueDate)); return result;
    }
    public static List<Task> sortedByPriority(Collection<Task> tasks) {
        List<Task> result = new ArrayList<>(tasks);
        result.sort(Comparator.comparingInt(Task::getPriority).reversed()); return result;
    }
    public static List<Task> linearSearch(Collection<Task> tasks, String query) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) if (t.getTitle().toLowerCase().contains(query.toLowerCase())) result.add(t);
        return result;
    }
    public static Task binarySearchById(List<Task> sorted, int id) {
        int lo=0, hi=sorted.size()-1;
        while(lo<=hi){ int mid=(lo+hi)/2, value=sorted.get(mid).getId(); if(value==id)return sorted.get(mid); if(value<id)lo=mid+1;else hi=mid-1; }
        return null;
    }
    public static class DateTree {
        private static class Node { Task task; Node left,right; Node(Task t){task=t;} }
        private Node root;
        public void insert(Task t){ root=insert(root,t); }
        private Node insert(Node n,Task t){ if(n==null)return new Node(t); if(t.getDueDate().isBefore(n.task.getDueDate()))n.left=insert(n.left,t);else n.right=insert(n.right,t);return n; }
        public List<Task> inOrder(){ List<Task> out=new ArrayList<>(); walk(root,out); return out; }
        private void walk(Node n,List<Task> out){if(n==null)return;walk(n.left,out);out.add(n.task);walk(n.right,out);}
    }
    public static class DependencyGraph {
        private final Map<Integer,Set<Integer>> edges=new LinkedHashMap<>();
        public boolean addDependency(int task,int prerequisite){
            edges.computeIfAbsent(task,k->new LinkedHashSet<>()); edges.computeIfAbsent(prerequisite,k->new LinkedHashSet<>());
            if(task==prerequisite || reachable(prerequisite,task,new HashSet<>())) return false;
            edges.get(task).add(prerequisite); return true;
        }
        private boolean reachable(int from,int target,Set<Integer> seen){if(from==target)return true;if(!seen.add(from))return false;for(int n:edges.getOrDefault(from,Set.of()))if(reachable(n,target,seen))return true;return false;}
        public String describe(){StringBuilder b=new StringBuilder();for(var e:edges.entrySet())for(int p:e.getValue())b.append("Tarea #").append(e.getKey()).append(" depende de tarea #").append(p).append('\n');return b.length()==0?"Aún no hay dependencias.":b.toString();}
    }
}
