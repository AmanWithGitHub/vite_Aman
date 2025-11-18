package dashboard;

import java.util.Date;

public class SalesRecord {
    public Date date;
    public String product;
    public String category;
    public int amount;

    public SalesRecord(String date, String product, String category, int amount) {
        this.date = date;
        this.product = product;
        this.category = category;
        this.amount = amount;
    }
}
