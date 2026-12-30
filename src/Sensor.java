import java.io.BufferedReader;
import java.net.URI;
import java.util.concurrent.TimeUnit;

/**
 * Created on 12/21/26.
 *
 * @author Elbek
 */
public class Sensor {

    private static String runCommand(String... command){
        try {
            ProcessBuilder builder = new
            ProcessBuilder(command) ;
            Process process = builder.start();

            try (BufferedReader reader = process.inputReader();
                 BufferedReader errorReader = process.errorReader()) {

                boolean isFinished = process.waitFor(2, TimeUnit.SECONDS);
                if (!isFinished){
                    process.destroy();
                    return null;
                }
                String response = "";

                if (process.exitValue() != 0){
                    for (String line; (line = errorReader.readLine()) != null; response += line);
                    System.err.println(response);
                    return null;
                }

                for (String line; (line = reader.readLine()) != null; response += line);

                return response;
            }

        }catch (Exception e){
            System.err.println(e);
            return null;
        }
    }

    static String getFrontmostApp(){
        return runCommand("osascript",
                    "-e",
                    "tell application \"System Events\" to get name of first application process whose frontmost is true");
    }

    static String getWindowTitle(){
        return runCommand("osascript",
                    "-e", """
                        tell application "System Events"
                            set p to first application process whose frontmost is true
                            if (count of windows of p) > 0 then
                                return name of window 1 of p
                            else
                                return ""
                            end if
                        end tell
                        """);
    }

    static String getIdleSeconds(){
        return runCommand("sh", "-c", "ioreg -c IOHIDSystem | awk '/HIDIdleTime/ {print int($NF/1000000000); exit}'");
    }

    private static String hostOf(String url){
        if (url == null) return null;
        try {
            return URI.create(url).getHost();
        } catch (IllegalArgumentException e){
            return null;
        }
    }

    static String getBrowserSite(){
        String url = runCommand("osascript" , "-e", "tell application \"Google Chrome\" to get URL of active tab of front window");
        return hostOf(url);
    }

    static String getBrowserTitle(){
        return runCommand("osascript","-e", "tell application \"Google Chrome\" to get title of active tab of front window");
    }
}
