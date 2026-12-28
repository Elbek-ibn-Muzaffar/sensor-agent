//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main(){
    runSensor();
}

static void takeSample(){
    try{
        String sample = LocalDateTime.now()+"|" + Sensor.getFrontmostApp()+" | "+ Sensor.getWindowTitle() + " | "+Sensor.getIdleSeconds();
        System.out.println(sample);
    }catch (Exception e){
        System.err.println(e);
    }
}


static void runSensor(){
    var scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(()->takeSample(), 0, 15, TimeUnit.SECONDS);

}
