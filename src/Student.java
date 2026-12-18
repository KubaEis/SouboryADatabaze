public class Student {
    private String jmeno;
    private int vek;
    private String trida;

    public Student(String jmeno, int vek, String trida) {
        this.jmeno = jmeno;
        this.vek = vek;
        this.trida = trida;
    }

    public String getJmeno() {
        return jmeno;
    }

    public void setJmeno(String jmeno) {
        this.jmeno = jmeno;
    }

    public int getVek() {
        return vek;
    }

    public void setVek(int vek) {
        this.vek = vek;
    }

    public String getTrida() {
        return trida;
    }

    public void setTrida(String trida) {
        this.trida = trida;
    }
}
