package es.cls.ctsc.objects;

/**
 * Created by abdabughazaleh . 2019-09-04
 **/
public class FolderStructure {

	private String label;
	private long dkey;
	private String referanceNumber;
	private String receivdDate;

	public FolderStructure() {
		super();
	}

	public FolderStructure(String label, long dkey, String referanceNumber, String receivdDate) {
		super();
		this.label = label;
		this.dkey = dkey;
		this.referanceNumber = referanceNumber;
		this.receivdDate = receivdDate;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public long getDkey() {
		return dkey;
	}

	public void setDkey(long dkey) {
		this.dkey = dkey;
	}

	public String getReferanceNumber() {
		return referanceNumber;
	}

	public void setReferanceNumber(String referanceNumber) {
		this.referanceNumber = referanceNumber;
	}

	public String getReceivdDate() {
		return receivdDate;
	}

	public void setReceivdDate(String receivdDate) {
		this.receivdDate = receivdDate;
	}

	@Override
	public String toString() {
		return "FolderStructure [label=" + label + ", dkey=" + dkey + ", referanceNumber=" + referanceNumber
				+ ", receivdDate=" + receivdDate + "]";
	}

}
