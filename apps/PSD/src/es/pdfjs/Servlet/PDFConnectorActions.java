package es.pdfjs.Servlet;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import es.cls.core.clsParams;
import es.cls.core.clsStaticData;
import es.cls.core.session.CurrentESSession;
import es.cls.core.tools.ESException;
import es.cls.ctsc.CTSConnectorActions;
import es.cls.pool.TmpFile;
import es.pdfjs.annotations.AnnotationsBO;
import es.srv.core.ESServlet;

public class PDFConnectorActions extends CTSConnectorActions {
	
	public PDFConnectorActions()
	{
		super();
	}

	public boolean executeTask(clsParams params) {
		boolean bret = false;
		this.params = params;
		String sCmd = getParamS("C", null);
		try {
			if (sCmd == null || sCmd.length() == 0) {
				processError("no command was passed to dispatcher. add a C parameter");
			} else {
				if (CurrentESSession.isGuestUser()) {
					throw new ESException("AuthenticationFailed", null);
				}
			}
			clsStaticData.tra.debug(">> Executing " + "cmd_" + sCmd.toLowerCase());
//			Method mMeth = getClass().getDeclaredMethod("cmd_" + sCmd.toLowerCase());
			Method mMeth = getClass().getMethod("cmd_" + sCmd.toLowerCase(), (Class[]) null);
			mMeth.invoke(this, (Object[]) null);
			bret = true;

		} catch (NoSuchMethodException nsme) {
			// unknown command
			processError("The '" + sCmd + "' action is not defined yet");

		} catch (SecurityException se) {
			// command unaccessible (should not happen since we have all rights
			// on this class)
			processError("The '" + sCmd + "' action is not available");

		} catch (IllegalAccessException iae) {
			// illegal access to command (should not happen)
			processError("The '" + sCmd + "' action is unaccessible");

		} catch (IllegalArgumentException iae) {
			// my mistake in that case
			processError("The developper made a mistake in his coding");

		} catch (InvocationTargetException ite) {
			// command generated an exception
			Throwable e = ite.getTargetException();
			String sEMessage = "";

			e.printStackTrace();

			sEMessage = e.getMessage();
			if (sEMessage == null || sEMessage.length() == 0) {
				sEMessage = clsStaticData.transKeyWord("UnkownError", CurrentESSession.getPreferedUserLanguage());
			}

			processError(sEMessage);
		} catch (Exception e) {
			processError(e.getMessage());
		}
		if (getResponseType() == ResponseType.none) {
			clsStaticData.tra.warn(
					"Command " + sCmd + " in Service " + getClass().getName() + " did not return anything to client");
		}
		return bret;
	}
	
	
	
	
	
	public void cmd_uploadscanfile() throws Exception {
		String userCode = getParamS("userCode", "");
		String attachmentId = getParamS("attachmentId", "");
		String dkey = getParamS("dkey", "");
		String pageId = getParamS("pageId", "");
		String key = getParamS("key", "");
		
		
		org.json.JSONObject jsonRet = new org.json.JSONObject();
		 AnnotationsBO annotationsBO = new AnnotationsBO();
		
		File f = new File(ESServlet.getUploadedFilePath(this.params, ""));
		String filename = f.getName();
			String path=f.getPath();
			String newdkey="";
			
			 String originalFileExtension = filename.substring(
					 filename.lastIndexOf("."));
			
			 
			String uploadedFileLocation=path;
				
					
					if(!originalFileExtension.equalsIgnoreCase(".pdf")){
						
						
						TmpFile tempp= annotationsBO.converttoPdffile(filename, path);
						
						
						uploadedFileLocation = tempp.getPathName();
						
					}
					
					
					try {
						newdkey=annotationsBO.insertFilePageById(Integer.parseInt(attachmentId), Integer.parseInt(dkey), Integer.parseInt(pageId), key, uploadedFileLocation,userCode,"Scanner");
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
					
					
				
					jsonRet.put("newdkey", newdkey);
			
			processJsonO(jsonRet);
					
				
		}
	}
	
	
