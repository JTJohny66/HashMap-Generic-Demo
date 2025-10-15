

public class Main {
    public static void main(String[] args) {
        GenericHashTable<String, Integer> map = new GenericHashTable<>();

        map.put("alpha", 1);
        map.put("beta", 2);
        map.put("gamma", 3);

        System.out.println("map: " + map);
        System.out.println("size: " + map.size());
        System.out.println("get(beta): " + map.get("beta"));

        map.put("beta", 42); // update
        System.out.println("after update beta -> 42: " + map.get("beta"));

        map.remove("alpha");
        System.out.println("after remove alpha, contains alpha? " + map.containsKey("alpha"));
        System.out.println("final map: " + map);
    }
}
