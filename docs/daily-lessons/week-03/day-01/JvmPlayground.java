public class JvmPlayground {
    static class Parent {
        static { System.out.println("Parent initialized"); }
    }
    static class Child extends Parent {
        static final int CONSTANT = 42;
        static int value = init();
        static int init() { System.out.println("Child initialized"); return 7; }
    }
    public static void main(String[] args) throws Exception {
        System.out.println(Child.CONSTANT);
        Class<?> c = Class.forName("JvmPlayground$Child", false, JvmPlayground.class.getClassLoader());
        System.out.println(c.getSimpleName());
        System.out.println(Child.value);
        assert Child.value == 7;
        System.out.println("Checks passed");
    }
}
