package es.data.source;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Map;

public class TransferMemoDS implements Serializable {

	private String refNum;
	private String createHijriDate;
	private String label;
	private String source;
	private Integer priority_1 = 0;
	private Integer priority_2 = 0;
	private Integer priority_3 = 0;
	private Integer priority_4 = 0;
	private Integer priority_5 = 0;
	private Integer priority_6 = 0;
	private Integer priority_7 = 0;
	private Integer priority_8 = 0;
	private Integer priority_9 = 0;
	private Integer priority_10 = 0;

	
	private Integer highPos_1 = 0;
	private Integer highPos_2 = 0;
	private Integer highPos_3 = 0;
	private Integer highPos_4 = 0;
	private Integer highPos_5 = 0;
	private Integer highPos_6 = 0;

	private Integer agency_1 = 0;
	private Integer agency_2 = 0;
	private Integer agency_3 = 0;
	private Integer agency_4 = 0;
	private Integer agency_5 = 0;
	private Integer agency_6 = 0;
	private Integer agency_7 = 0;

	private Integer manager_1 = 0;
	private Integer manager_2 = 0;
	private Integer manager_3 = 0;
	private Integer manager_4 = 0;
	private Integer manager_5 = 0;
	private Integer manager_6 = 0;
	private Integer manager_7 = 0;
	private Integer manager_8 = 0;
	private Integer manager_9 = 0;
	private Integer manager_10 = 0;
	private Integer manager_11 = 0;
	private Integer manager_12 = 0;
	private Integer manager_13 = 0;
	private Integer manager_14 = 0;
	private Integer manager_15 = 0;
	private Integer manager_16 = 0;
	private Integer manager_17 = 0;
	private Integer manager_18 = 0;
	private Integer manager_19 = 0;

	private Integer purpose_1 = 0;
	private Integer purpose_2 = 0;
	private Integer purpose_3 = 0;
	private Integer purpose_4 = 0;
	private Integer purpose_5 = 0;
	private Integer purpose_6 = 0;
	private Integer purpose_7 = 0;
	private Integer purpose_8 = 0;
	private Integer purpose_9 = 0;

	private String ma3alyAmin = "............";
	private String sa3adAmin = "............";
	
	private String notes = "";

	public TransferMemoDS(String refNum, String createHijriDate, String label, String source, String priority,
			String purpose, ArrayList<String> agency, ArrayList<String> managers , ArrayList<String> highPos , Map<Integer, String> highPosNames , String notes) {

		this.refNum = refNum.replaceAll("0", "\u0660").replaceAll("1", "\u0661").replaceAll("2", "\u0662")
				.replaceAll("3", "\u0663").replaceAll("4", "\u0664").replaceAll("5", "\u0665").replaceAll("6", "\u0666")
				.replaceAll("7", "\u0667").replaceAll("8", "\u0668").replaceAll("9", "\u0669");
		this.createHijriDate = createHijriDate.replaceAll("0", "\u0660").replaceAll("1", "\u0661")
				.replaceAll("2", "\u0662").replaceAll("3", "\u0663").replaceAll("4", "\u0664").replaceAll("5", "\u0665")
				.replaceAll("6", "\u0666").replaceAll("7", "\u0667").replaceAll("8", "\u0668")
				.replaceAll("9", "\u0669");
		;
		this.label = label;
		this.source = source;

		this.notes = notes;
		
		setPriority(priority);
		setPurpose(purpose);
		setAgency(agency);
		setManagers(managers);
		setHighPos(highPos , highPosNames);
	}

	private TransferMemoDS() {

	}

	public String getRefNum() {
		return refNum;
	}

	public String getCreateHijriDate() {
		return createHijriDate;
	}

	public String getLabel() {
		return label;
	}

	public String getSource() {
		return source;
	}

	public Integer getPriority_1() {
		return priority_1;
	}

	public Integer getPriority_2() {
		return priority_2;
	}

	public Integer getPriority_3() {
		return priority_3;
	}

	public Integer getPriority_4() {
		return priority_4;
	}

	public Integer getPriority_5() {
		return priority_5;
	}

	public Integer getPriority_6() {
		return priority_6;
	}

	public Integer getPriority_7() {
		return priority_7;
	}

	public Integer getPriority_8() {
		return priority_8;
	}

	public Integer getPriority_9() {
		return priority_9;
	}

	public Integer getPriority_10() {
		return priority_10;
	}

	public Integer getHighPos_1() {
		return highPos_1;
	}

	public Integer getHighPos_2() {
		return highPos_2;
	}

	public Integer getAgency_1() {
		return agency_1;
	}

	public Integer getAgency_2() {
		return agency_2;
	}

	public Integer getAgency_3() {
		return agency_3;
	}

	public Integer getAgency_4() {
		return agency_4;
	}

	public Integer getAgency_5() {
		return agency_5;
	}

	public Integer getAgency_6() {
		return agency_6;
	}

	public Integer getAgency_7() {
		return agency_7;
	}

	public Integer getManager_1() {
		return manager_1;
	}

	public Integer getManager_2() {
		return manager_2;
	}

	public Integer getManager_3() {
		return manager_3;
	}

	public Integer getManager_4() {
		return manager_4;
	}

	public Integer getManager_5() {
		return manager_5;
	}

	public Integer getManager_6() {
		return manager_6;
	}

	public Integer getManager_7() {
		return manager_7;
	}

	public Integer getManager_8() {
		return manager_8;
	}

	public Integer getManager_9() {
		return manager_9;
	}

	public Integer getManager_10() {
		return manager_10;
	}

	public Integer getManager_11() {
		return manager_11;
	}

	public Integer getManager_12() {
		return manager_12;
	}

	public Integer getManager_13() {
		return manager_13;
	}

	public Integer getManager_14() {
		return manager_14;
	}

	public Integer getManager_15() {
		return manager_15;
	}

	public Integer getManager_16() {
		return manager_16;
	}

	public Integer getManager_17() {
		return manager_17;
	}

	public Integer getManager_18() {
		return manager_18;
	}

	public Integer getManager_19() {
		return manager_19;
	}

	public Integer getPurpose_1() {
		return purpose_1;
	}

	public Integer getPurpose_2() {
		return purpose_2;
	}

	public Integer getPurpose_3() {
		return purpose_3;
	}

	public Integer getPurpose_4() {
		return purpose_4;
	}

	public Integer getPurpose_5() {
		return purpose_5;
	}

	public Integer getPurpose_6() {
		return purpose_6;
	}

	public Integer getPurpose_7() {
		return purpose_7;
	}

	public Integer getPurpose_8() {
		return purpose_8;
	}

	public Integer getPurpose_9() {
		return purpose_9;
	}

	public Integer getHighPos_3() {
		return highPos_3;
	}

	public Integer getHighPos_4() {
		return highPos_4;
	}

	public Integer getHighPos_5() {
		return highPos_5;
	}

	public Integer getHighPos_6() {
		return highPos_6;
	}

	public String getMa3alyAmin() {
		return ma3alyAmin;
	}

	public String getSa3adAmin() {
		return sa3adAmin;
	}

	public String getNotes() {
		return notes;
	}

	public void setPriority(String priority) {
		if (priority != null) {
			if ("1".equalsIgnoreCase(priority)) {
				priority_1 = 1;
			} else if ("2".equalsIgnoreCase(priority)) {
				priority_2 = 2;
			} else if ("3".equalsIgnoreCase(priority)) {
				priority_3 = 3;
			} else if ("4".equalsIgnoreCase(priority)) {
				priority_4 = 4;
			} else if ("5".equalsIgnoreCase(priority)) {
				priority_5 = 5;
			} else if ("6".equalsIgnoreCase(priority)) {
				priority_6 = 6;
			} else if ("7".equalsIgnoreCase(priority)) {
				priority_7 = 7;
			}else if ("8".equalsIgnoreCase(priority)) {
				priority_8 = 8;
			}else if ("9".equalsIgnoreCase(priority)) {
				priority_9 = 9;
			}else if ("10".equalsIgnoreCase(priority)) {
				priority_10 = 10;
			}
		}
	}

	public void setPurpose(String purpose) {
		if (purpose != null) {
			if ("1".equalsIgnoreCase(purpose)) {
				purpose_1 = 1;
			} else if ("2".equalsIgnoreCase(purpose)) {
				purpose_2 = 2;
			} else if ("3".equalsIgnoreCase(purpose)) {
				purpose_3 = 3;
			} else if ("4".equalsIgnoreCase(purpose)) {
				purpose_4 = 4;
			} else if ("5".equalsIgnoreCase(purpose)) {
				purpose_5 = 5;
			} else if ("6".equalsIgnoreCase(purpose)) {
				purpose_6 = 6;
			} else if ("7".equalsIgnoreCase(purpose)) {
				purpose_7 = 7;
			} else if ("8".equalsIgnoreCase(purpose)) {
				purpose_8 = 8;
			} else if ("9".equalsIgnoreCase(purpose)) {
				purpose_9 = 9;
			}
		}
	}

	public void setHighPos(ArrayList<String> list , Map<Integer, String> highPosNames){
	
		if(list != null){
			for (String index : list) {
				if ("1".equalsIgnoreCase(index)) {
					highPos_1 = 1;
				} else if ("2".equalsIgnoreCase(index)) {
					highPos_2 = 2;
				} else if ("3".equalsIgnoreCase(index)) {
					highPos_3 = 3;
				} else if ("4".equalsIgnoreCase(index)) {
					highPos_4 = 4;
				} 
				
				if(Integer.parseInt(index) >= 5 && Integer.parseInt(index) <= 8 ){
					highPos_5 = 5;
					ma3alyAmin = highPosNames.get(Integer.parseInt(index));
				}
				
				if(Integer.parseInt(index) >= 9 && Integer.parseInt(index) <= 20 ){
					highPos_6 = 6;
					sa3adAmin = highPosNames.get(Integer.parseInt(index));;
				}

			}
		}
	}
	
	public void setAgency(ArrayList<String> list) {
		if (list != null)
			for (String index : list) {
				if ("24".equalsIgnoreCase(index)) {
					agency_1 = 24;
				} else if ("25".equalsIgnoreCase(index)) {
					agency_2 = 25;
				} else if ("26".equalsIgnoreCase(index)) {
					agency_3 = 26;
				} else if ("27".equalsIgnoreCase(index)) {
					agency_4 = 27;
				} else if ("28".equalsIgnoreCase(index)) {
					agency_5 = 28;
				} else if ("29".equalsIgnoreCase(index)) {
					agency_6 = 29;
				} else if ("30".equalsIgnoreCase(index)) {
					agency_7 = 30;
				}
			}
	}

	public void setManagers(ArrayList<String> list) {
		if (list != null)
			for (String index : list) {
				if ("31".equalsIgnoreCase(index)) {
					manager_1 = 31;
				} else if ("32".equalsIgnoreCase(index)) {
					manager_2 = 32;
				} else if ("33".equalsIgnoreCase(index)) {
					manager_3 = 33;
				} else if ("34".equalsIgnoreCase(index)) {
					manager_4 = 34;
				} else if ("35".equalsIgnoreCase(index)) {
					manager_5 = 35;
				} else if ("36".equalsIgnoreCase(index)) {
					manager_6 = 36;
				} else if ("37".equalsIgnoreCase(index)) {
					manager_7 = 37;
				} else if ("38".equalsIgnoreCase(index)) {
					manager_8 = 38;
				} else if ("39".equalsIgnoreCase(index)) {
					manager_9 = 39;
				} else if ("40".equalsIgnoreCase(index)) {
					manager_10 = 40;
				} else if ("41".equalsIgnoreCase(index)) {
					manager_11 = 41;
				} else if ("42".equalsIgnoreCase(index)) {
					manager_12 = 42;
				} else if ("43".equalsIgnoreCase(index)) {
					manager_13 = 43;
				} else if ("44".equalsIgnoreCase(index)) {
					manager_14 = 44;
				} else if ("45".equalsIgnoreCase(index)) {
					manager_15 = 45;
				} else if ("46".equalsIgnoreCase(index)) {
					manager_16 = 46;
				} else if ("47".equalsIgnoreCase(index)) {
					manager_17 = 47;
				} else if ("48".equalsIgnoreCase(index)) {
					manager_18 = 48;
				} else if ("49".equalsIgnoreCase(index)) {
					manager_19 = 49;
				}
			}
	}

}
