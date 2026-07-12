package es.data.source;

import java.io.Serializable;

public class TransactionChartDS implements Serializable {

	private String status;
	private String title;
	private String doneTrx;
	private String underWorkTrx;
	private String latedTrx;
	private Long count;

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}


	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDoneTrx() {
		return doneTrx;
	}

	public void setDoneTrx(String doneTrx) {
		this.doneTrx = doneTrx;
	}

	public String getUnderWorkTrx() {
		return underWorkTrx;
	}

	public void setUnderWorkTrx(String underWorkTrx) {
		this.underWorkTrx = underWorkTrx;
	}

	public String getLatedTrx() {
		return latedTrx;
	}

	public void setLatedTrx(String latedTrx) {
		this.latedTrx = latedTrx;
	}

	public Long getCount() {
		return count;
	}

	public void setCount(Long count) {
		this.count = count;
	}

}
