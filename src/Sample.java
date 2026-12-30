public record Sample(String ts, String app, String title,String site, String idle) {
    private static String escape(String s){
        s = s.replace("\\", "\\\\");
        s = s.replace("\t", "\\t");
        s = s.replace("\"", "\\\"");
        s = s.replace("\n", "\\n");
        return s;
    }

    private static String quote(String s){
        if (s == null) return "null";
        return "\"" + escape(s) + "\"";
    }

    String toJson(){
        return "{\"ts\":" + quote(ts)
                + ",\"app\":" + quote(app)
                + ",\"title\":" + quote(title)
                + ",\"idle\":" + idle
                + ",\"site\":" + quote(site)
                + "}";
    }
}
