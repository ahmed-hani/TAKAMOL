package es.ipadCts.searchCorresp;

import java.util.HashMap;
import java.util.List;

import es.ipadCts.correspondence.CorrespondenceInboxVO;

public class SearchCorrespondencesVO
{
	private int Total ;
	private List<HashMap>   Correspondences;
//    public List Correspondences ;
    private String ErrorMessage;
	private int Status  ;
	public String getErrorMessage()
	{
		return ErrorMessage;
	}
	public void setErrorMessage(String errorMessage)
	{
		ErrorMessage = errorMessage;
	}
	public List<HashMap> getCorrespondences() {
		return Correspondences;
	}
	public void setCorrespondences(List<HashMap> correspondences) {
		Correspondences = correspondences;
	}
	public int getTotal() {
		return Total;
	}
	public void setTotal(int total) {
		Total = total;
	}
	public int getStatus() {
		return Status;
	}
	public void setStatus(int status) {
		Status = status;
	}
	
}
