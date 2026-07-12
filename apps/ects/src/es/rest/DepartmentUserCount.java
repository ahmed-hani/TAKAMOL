package es.rest;

import java.util.List;

 

public class DepartmentUserCount{
	private boolean scucess;
	private String  Count;
	private String  Message;
	List<DepartmentCount> Documents;
	
	

 
   public boolean isScucess() {
		return scucess;
	}




	public void setScucess(boolean scucess) {
		this.scucess = scucess;
	}




	public String getCount() {
		return Count;
	}




	public void setCount(String count) {
		Count = count;
	}




	public String getMessage() {
		return Message;
	}




	public void setMessage(String message) {
		Message = message;
	}




	public List<DepartmentCount> getDocuments() {
		return Documents;
	}




	public void setDocuments(List<DepartmentCount> documents) {
		Documents = documents;
	}




public class DepartmentCount {
	public DepartmentCount() {
 		// TODO Auto-generated constructor stub
	}



	
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription_Ar() {
		return Description_Ar;
	}
	public void setDescription_Ar(String description_Ar) {
		Description_Ar = description_Ar;
	}
	public String getCount() {
		return count;
	}
	public void setCount(String count) {
		this.count = count;
	}




	private String name;
	private String Description_Ar;
	private String count;
 	 
	
	
	 



	
}
 
 


}

