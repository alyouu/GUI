package src;
public class Pesanan {
    private final int id;
    private final String pemesan;
    private final String menu;
    private final int jumlah;
    private final int subtotal;
    private final String status;

    public Pesanan(int id, String pemesan, String menu, int jumlah, int subtotal, String status) {
        this.id = id;
        this.pemesan = pemesan;
        this.menu = menu;
        this.jumlah = jumlah;
        this.subtotal = subtotal;
        this.status = status;
    }

    public int getId() { return id; }
    public String getPemesan() { return pemesan; }
    public String getMenu() { return menu; }
    public int getJumlah() { return jumlah; }
    public int getSubtotal() { return subtotal; }
    public String getStatus() { return status; }
}