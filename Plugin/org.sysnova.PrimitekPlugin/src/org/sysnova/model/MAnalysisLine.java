package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.adempiere.exceptions.AdempiereException;
import org.sysnova.model.X_LT_AnalysisLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MAnalysisLine extends X_LT_AnalysisLine{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/**
	 * 
	 */
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MAnalysisLine.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MAnalysisLine(Properties ctx, int LT_AnalysisLine_ID, String trxName) {
		super(ctx, LT_AnalysisLine_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MAnalysisLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MAnalysisLine get(Properties ctx, int LT_AnalysisLine_ID, int M_Product_ID) {
		MAnalysisLine retValue = null;
	    String sql = "SELECT * FROM LT_AnalysisLine WHERE LT_AnalysisLine_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_AnalysisLine_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MAnalysisLine(ctx, rs, null);
	            }
	            rs.close ();
	            pstmt.close ();
	            pstmt = null;
	       } catch (SQLException e){
	            s_log.log(Level.SEVERE, sql, e);
	       } 
	       try {
	            if (pstmt != null){
	               pstmt.close ();
	            }
	            pstmt = null;
	       } catch (SQLException e)	{
	            pstmt = null;
	       }
	       return retValue;
	}

	
	/**
	 *  [OPTIONAL] Called when the object load is complete
	 *  @param success success
	 */
	protected void loadComplete (boolean success)
	
	{
		
	}

	/**
	 * [OPTIONAL] Called before Save for Pre-Save Operation.
	 * @param newRecord new record
	 * @return true if record can be saved
	 */
	
	protected boolean beforeSave(boolean newRecord)
	{

		String sql = "";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		String LT_Test_Property_type=null;
		
		sql =" select LT_Test_Property_type from LT_Test_Property where LT_Test_Property_ID="+getLT_Test_Property_ID();
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				LT_Test_Property_type = rs.getString(1);
			
			}
		}
		catch (Exception e){
			log.severe("main - " + e);
		}
		finally
		{ 
			DB.close(rs, pstmt);
			rs = null; pstmt = null; 
		}
		if(LT_Test_Property_type!=null){
			
			BigDecimal minvalue=null;
			BigDecimal maxvalue=null;
			String boolen="";
			String standard=null;
			try{
				//BigDecimal percent=getnumberpercent();
				sql =" select minvalue,maxvalue,standard,boolean from LT_labTestLine" +
						" where LT_labTest_ID="+getLT_labTest_ID() +
						" and LT_Test_Property_ID="+getLT_Test_Property_ID();
				try
				{
					pstmt = DB.prepareStatement(sql, null);
					rs = pstmt.executeQuery();
					if (rs.next())
					{
						minvalue=rs.getBigDecimal(1);
						maxvalue=rs.getBigDecimal(2);
						standard=rs.getString(3);
						boolen  =rs.getString(4);
					}
				}
				catch (Exception e){
					log.severe("main - " + e);
				}
				finally
				{ 
					DB.close(rs, pstmt);
					rs = null; pstmt = null; 
				}
				
			}
			catch (Exception e) {
				//throw new AdempiereException("enter correct test result In Number/Percentage field.");
			}
			
			if(LT_Test_Property_type.contains("P") || LT_Test_Property_type.contains("N")){
				String Standardvalue="";
				String yesNo="";
				Standardvalue=getTestResult();
				yesNo=getBoolean();
				if(Standardvalue!=null){
					if(Standardvalue.length()!=0){
						throw new AdempiereException("enter test result only In Number/Percentage field.");
					}
				}
				if(yesNo!=null){
					if(yesNo.length()!=0){
						throw new AdempiereException("enter test result only In Number/Percentage field.");
					}
				}
				BigDecimal percent=getnumberpercent();
				if(percent.compareTo(Env.ONEHUNDRED.negate())==0){
					throw new AdempiereException("enter test result only In Number/Percentage field.");
				}
				if(percent.compareTo(maxvalue)==1){
					log.saveInfo("Warnning", "Test result value grater form standard value.");
				}
				if(percent.compareTo(minvalue)==-1){
					log.saveInfo("Warnning", "Test result value lower form standard value.");
				}
			}
			if(LT_Test_Property_type.contains("B")){
				String Standardvalue="";
				String yesNo="";
				Standardvalue=getTestResult();
				BigDecimal percent=getnumberpercent();
				
				if(Standardvalue!=null){
					if(Standardvalue.length()!=0){
						throw new AdempiereException("enter test result only In Boolean field.");
					}
				}
				if(percent.compareTo(Env.ZERO)==1){
					throw new AdempiereException("enter test result only In Boolean field.");
				}
				yesNo=getBoolean();
				if(yesNo!=null){
					if(yesNo.length()==0){
						throw new AdempiereException("enter test result only In Boolean field.");
					}
					if(boolen.compareTo(yesNo)!=0){
						log.saveInfo("Warnning", "Test result value lower form standard value.");
					}
				}
				else{
					throw new AdempiereException("enter test result In Boolean field.");
				}
			}
			if(LT_Test_Property_type.contains("C")){
				String Standardvalue="";
				String yesNo="";
				Standardvalue=getTestResult();
				BigDecimal percent=getnumberpercent();
				
				if(Standardvalue!=null){
					if(Standardvalue.length()==0){
						throw new AdempiereException("enter test result InCharacter field.");
					}
				}
				if(percent.compareTo(Env.ZERO)==1){
					throw new AdempiereException("enter test result only InCharacter field.");
				}
				yesNo=getBoolean();
				if(yesNo!=null){
					if(yesNo.length()!=0){
						throw new AdempiereException("enter test result only InCharacter field.");
					}
				}
				
			}
		}
		else
			throw new AdempiereException("Test Property Not found.");
		
		
		
		return true;
	
	}

	/**
	 * [OPTIONAL] Called after Save for Post-Save Operation
	 * @param newRecord new record
	 * @param success true if save operation was success
	 * @return if save was a success
	 */
	protected boolean afterSave (boolean newRecord, boolean success)
	{
		
		return success;
	}

	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete ()
	{
		return true;
	}
	
	/**
	 * [OPTIONAL] Executed after Delete operation.
	 * @param success true if record deleted
	 * @return true if delete is a success
	 */
	protected boolean afterDelete (boolean success)
	{
		return success;
	}

	public void setProcessed(boolean b) {
		// TODO Auto-generated method stub
		
	}

	public void setProcessing(boolean b) {
		// TODO Auto-generated method stub
		
	}
	
	/**
	 *  [OPTIONAL] A nice string representation for your object
	 *  @return String representation
	 */

	
}
