public class MyClass {

    public void publicMethod1() {
        System.out.println("publicMethod1()");
    }

    public void publicMethod2() {
        System.out.println("publicMethod2()");
    }

    public int publicMethod3(int x) {
        System.out.println("publicMethod3(" + x + ")");
        return x * 2;
    }
    @Repeat(times = 2)
    protected void protectedMethod1() {
        System.out.println("protectedMethod1()");
    }

    @Repeat(times = 3)
    protected void protectedMethod2(String msg) {
        System.out.println("protectedMethod2(" + msg + ")");
    }

    protected void protectedMethod3() {
        System.out.println("protectedMethod3() — не аннотирован");
    }
    @Repeat(times = 4)
    private void privateMethod1(int a, int b) {
        System.out.println("privateMethod1(" + a + ", " + b + ") -> сумма = " + (a + b));
    }

    @Repeat(times = 2)
    private void privateMethod2(String text) {
        System.out.println("privateMethod2(\"" + text + "\")");
    }

    @Repeat(times = 1)
    private void privateMethod3(double value) {
        System.out.println("privateMethod3(" + value + ")");
    }
}