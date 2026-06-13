import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Transaction {

    private int amount;
    private LocalDateTime dateTime;
    private TransactionType type;

    Transaction(int amount, String date, String time, TransactionType type) {
        this.amount = amount;
        this.dateTime = LocalDateTime.of(LocalDate.parse(date), LocalTime.parse(time));
        this.type = type;
    }

    Transaction(int amount, LocalDateTime dateTime, TransactionType type) {
        this.amount = amount;
        this.dateTime = dateTime;
        this.type = type;
    }

    @Override
    public String toString() {
        return dateTime.toLocalDate() + " " + dateTime.toLocalTime() +
                " " + type + " = " + amount;
    }
}
