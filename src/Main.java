//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
void main(){
    runSensor();
}

static void takeSample(){
    try{
        String app = Sensor.getFrontmostApp();
        String site = null;
        String title;
        if ("Google Chrome".equals(app)) {
            site = Sensor.getBrowserSite();
            title = Sensor.getBrowserTitle();
        }else {
            title = Sensor.getWindowTitle();
        }
        String sample = new Sample(LocalDateTime.now().toString(),app,title ,site,Sensor.getIdleSeconds()).toJson();
        System.out.println(sample);
        append(sample);
    }catch (Exception e){
        System.err.println(e);
    }
}

static void append(String line) throws IOException{
    Path dir = Path.of(System.getProperty("user.home"),".screenlog");
    Path file  = dir.resolve(LocalDate.now() + ".jsonl");

    Files.createDirectories(dir);
    Files.writeString(file, line + "\n", StandardOpenOption.CREATE, StandardOpenOption.APPEND);
}


static void runSensor(){
    var scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(()->takeSample(), 0, 15, TimeUnit.SECONDS);
}
