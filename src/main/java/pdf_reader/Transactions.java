package pdf_reader;

public class Transactions {

	int paymentNumber; 
	int interest; 
	int principal; 
	int totalEmi; 
	int outstandingPrincipal;
	
	public Transactions() {
	
	}
	public Transactions(int paymentNumber, int interest, int principal, int totalEmi, int outstandingPrincipal) {
		super();
		this.paymentNumber = paymentNumber;
		this.interest = interest;
		this.principal = principal;
		this.totalEmi = totalEmi;
		this.outstandingPrincipal = outstandingPrincipal;
	}
	public int getPaymentNumber() {
		return paymentNumber;
	}
	public void setPaymentNumber(int paymentNumber) {
		this.paymentNumber = paymentNumber;
	}
	public int getInterest() {
		return interest;
	}
	public void setInterest(int interest) {
		this.interest = interest;
	}
	public int getPrincipal() {
		return principal;
	}
	public void setPrincipal(int principal) {
		this.principal = principal;
	}
	public int getTotalEmi() {
		return totalEmi;
	}
	public void setTotalEmi(int totalEmi) {
		this.totalEmi = totalEmi;
	}
	public int getOutstandingPrincipal() {
		return outstandingPrincipal;
	}
	public void setOutstandingPrincipal(int outstandingPrincipal) {
		this.outstandingPrincipal = outstandingPrincipal;
	}
	@Override
	public String toString() {
		return "Transactions [paymentNumber=" + paymentNumber + ", interest=" + interest + ", principal=" + principal
				+ ", totalEmi=" + totalEmi + ", outstandingPrincipal=" + outstandingPrincipal + "]";
	}
	
	
}
