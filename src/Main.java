//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main() throws InterruptedException {
    Thread.sleep(5000);
    System.out.println(Sensor.getFrontmostApp()+" | "+ Sensor.getWindowTitle() + " | "+Sensor.getIdleSeconds());
}
