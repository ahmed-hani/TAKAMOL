package es.data.source;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class OperationRoomDS implements Serializable {

	private String title1 = "تكليفات المقام السامي";
	private String title2 = "تكاليف مجلس الشؤون الاقتصادية";
	private String title3 = "الأوامر السامية";
	private String title4 = "الديوان الملكي";
	private String title5 = "طلب التوجيه من المقام السامي";
	private String title6 = "هيئة الخبراء";
	private String title7 = "الجهات الرقابية: هيئة الرقابة ومكافحة الفساد- ديوان المحاسبة";

	private List<TransactionStatusDS> list1 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list2 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list3 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list4 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list5 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list6 = new ArrayList<TransactionStatusDS>();
	private List<TransactionStatusDS> list7 = new ArrayList<TransactionStatusDS>();

	private List<TransactionChartDS> chart1 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart2 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart3 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart4 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart5 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart6 = new ArrayList<TransactionChartDS>();
	private List<TransactionChartDS> chart7 = new ArrayList<TransactionChartDS>();
	
	
	private String fromDate;
	private String toDate;

	public String getTitle1() {
		return title1;
	}

	public void setTitle1(String title1) {
		this.title1 = title1;
	}

	public String getTitle2() {
		return title2;
	}

	public void setTitle2(String title2) {
		this.title2 = title2;
	}

	public String getTitle3() {
		return title3;
	}

	public void setTitle3(String title3) {
		this.title3 = title3;
	}

	public String getTitle4() {
		return title4;
	}

	public void setTitle4(String title4) {
		this.title4 = title4;
	}

	public String getTitle5() {
		return title5;
	}

	public void setTitle5(String title5) {
		this.title5 = title5;
	}

	public String getTitle6() {
		return title6;
	}

	public void setTitle6(String title6) {
		this.title6 = title6;
	}

	public String getTitle7() {
		return title7;
	}

	public void setTitle7(String title7) {
		this.title7 = title7;
	}

	public List<TransactionStatusDS> getList1() {
		return list1;
	}

	public void setList1(List<TransactionStatusDS> list1) {
		this.list1 = list1;
	}

	public List<TransactionStatusDS> getList2() {
		return list2;
	}

	public void setList2(List<TransactionStatusDS> list2) {
		this.list2 = list2;
	}

	public List<TransactionStatusDS> getList3() {
		return list3;
	}

	public void setList3(List<TransactionStatusDS> list3) {
		this.list3 = list3;
	}

	public List<TransactionStatusDS> getList4() {
		return list4;
	}

	public void setList4(List<TransactionStatusDS> list4) {
		this.list4 = list4;
	}

	public List<TransactionStatusDS> getList5() {
		return list5;
	}

	public void setList5(List<TransactionStatusDS> list5) {
		this.list5 = list5;
	}

	public List<TransactionStatusDS> getList6() {
		return list6;
	}

	public void setList6(List<TransactionStatusDS> list6) {
		this.list6 = list6;
	}

	public List<TransactionStatusDS> getList7() {
		return list7;
	}

	public void setList7(List<TransactionStatusDS> list7) {
		this.list7 = list7;
	}

	public List<TransactionChartDS> getChart1() {
		return chart1;
	}

	public void setChart1(List<TransactionChartDS> chart1) {
		this.chart1 = chart1;
	}

	public List<TransactionChartDS> getChart2() {
		return chart2;
	}

	public void setChart2(List<TransactionChartDS> chart2) {
		this.chart2 = chart2;
	}

	public List<TransactionChartDS> getChart3() {
		return chart3;
	}

	public void setChart3(List<TransactionChartDS> chart3) {
		this.chart3 = chart3;
	}

	public List<TransactionChartDS> getChart4() {
		return chart4;
	}

	public void setChart4(List<TransactionChartDS> chart4) {
		this.chart4 = chart4;
	}

	public List<TransactionChartDS> getChart5() {
		return chart5;
	}

	public void setChart5(List<TransactionChartDS> chart5) {
		this.chart5 = chart5;
	}

	public List<TransactionChartDS> getChart6() {
		return chart6;
	}

	public void setChart6(List<TransactionChartDS> chart6) {
		this.chart6 = chart6;
	}

	public List<TransactionChartDS> getChart7() {
		return chart7;
	}

	public void setChart7(List<TransactionChartDS> chart7) {
		this.chart7 = chart7;
	}

	public String getFromDate() {
		return fromDate;
	}

	public void setFromDate(String fromDate) {
		this.fromDate = fromDate;
	}

	public String getToDate() {
		return toDate;
	}

	public void setToDate(String toDate) {
		this.toDate = toDate;
	}

}
