package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.adempiere.exceptions.AdempiereException;
import org.sysnova.model.X_LT_labTestLine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MlabTestLine extends X_LT_labTestLine{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;
	private static final int LT_LabTestLine_ID = 0;
	private static final int M_Product_ID = 0;
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MlabTestLine.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MlabTestLine(Properties ctx, int LT_LabTestLine_ID, String trxName) {
		super(ctx, LT_LabTestLine_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MlabTestLine(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MlabTestLine get(Properties ctx, int LT_LabTestLine_ID, int M_Product_ID) {
		MlabTestLine retValue = null;
	    String sql = "SELECT * FROM LT_LabTestLine WHERE LT_LabTestLine_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_LabTestLine_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MlabTestLine(ctx, rs, null);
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
			if(LT_Test_Property_type.contains("P") || LT_Test_Property_type.contains("N")){
				BigDecimal MaxValue=getMaxValue();
				BigDecimal MinValue=getMinValue();
				if(MaxValue.compareTo(MinValue)!=1)
					throw new AdempiereException("MaxValue must greater than MinValue");
			}
			if(LT_Test_Property_type.contains("B")){
				String Booleanvalue=null;
				try{
					Booleanvalue=getBoolean();
					if(Booleanvalue.contains("Y") || Booleanvalue.contains("N")){
						
					}else
						throw new AdempiereException("Select Yes/No field Only.");
				}
				catch (Exception e) {
					throw new AdempiereException("Select Yes/No field Only.");
				}
				
			}
			if(LT_Test_Property_type.contains("C")){
				String Standardvalue=getStandard();
				try{
					if(Standardvalue.length()<1){
						throw new AdempiereException("Give Standard Specification");
					}
				}
				catch (Exception e) {
					throw new AdempiereException("Give Standard Specification");
				}
					
			}
		}
		else
			throw new AdempiereException("Test Property type Not found.");
		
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





