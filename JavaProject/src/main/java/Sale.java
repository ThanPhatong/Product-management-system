
import java.math.BigDecimal;
import java.sql.Timestamp;

public class Sale {

    private int orderId;
    private String customerName;
    private Timestamp orderDate;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String orderStatus;

    public Sale(
            int orderId,
            String customerName,
            Timestamp orderDate,
            BigDecimal totalAmount,
            String paymentMethod,
            String orderStatus
    ) {
        this.orderId = orderId;
        this.customerName = customerName;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.paymentMethod = paymentMethod;
        this.orderStatus = orderStatus;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getOrderStatus() {
        return orderStatus;
    }
}
