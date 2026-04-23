package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.sysnova.model.X_LT_SampleRegistration;
import org.adempiere.exceptions.DBException;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MCashLine;
import org.compiere.model.MConversionRate;
import org.compiere.model.MDocType;
import org.compiere.model.MInOut;
import org.compiere.model.MInOutLine;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;

public class MSampleRegistration extends X_LT_SampleRegistration implements DocAction{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;

	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MSampleRegistration.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MSampleRegistration(Properties ctx, int LT_SampleRegistration_ID, String trxName) {
		super(ctx, LT_SampleRegistration_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MSampleRegistration(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MSampleRegistration get(Properties ctx, int LT_SampleRegistration_ID, int M_Product_ID) {
		MSampleRegistration retValue = null;
	    String sql = "SELECT * FROM LT_SampleRegistration WHERE LT_SampleRegistration_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_SampleRegistration_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MSampleRegistration(ctx, rs, null);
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
		
		BigDecimal SampleQty= getSampleQty();
		if(SampleQty.compareTo(Env.ZERO)!=1){
			//log.saveError("Error", "Sample Quantity should be grater then Zero");
			//return false;
		}
		
		System.out.println("getSampleType::"+ getSampleType() );
		if(getSampleType().equals("4")) {
			 if(isGRN() && isIPC()) {
				 log.saveError("Error", "GRN & IPC cannot be selected at the same time");
				 return false;
			 }
		}
   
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

	/**	Process Message 			*/
	protected String		m_processMsg = null;
	/**	Just Prepared Flag			*/
	protected boolean		m_justPrepared = false;
	@Override
	public boolean processIt(String processAction) throws Exception {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine (this, getDocStatus());
		return engine.processIt (processAction, getDocAction());
	}

	@Override
	public boolean unlockIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setProcessing(false);
		return true;
	}

	@Override
	public boolean invalidateIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	}

	@Override
	public String prepareIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
	
		String sql = "SELECT coalesce(LT_SampleRegistrationLine_ID,0) FROM LT_SampleRegistration "
				+ "where  LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
		int count1 =DB.getSQLValue(get_TrxName(), sql);
		
		if(count1<=0) {
			m_processMsg=" No Line found.";
			return DocAction.STATUS_Invalid;
		}
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;
	
		m_justPrepared = true;
		if (!DOCACTION_Complete.equals(getDocAction()))
			setDocAction(DOCACTION_Complete);
		return DocAction.STATUS_InProgress;
	}

	@Override
	public boolean approveIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(true);
		return true;
	}

	@Override
	public boolean rejectIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		setIsApproved(false);
		return true;
	}

	@Override
	public String completeIt() {

		//	Re-Check
		if (!m_justPrepared)
		{
			String status = prepareIt();
			m_justPrepared = false;
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		
		//	Implicit Approval
		if (!isApproved())
			approveIt();
		//
		if (log.isLoggable(Level.INFO)) log.info(toString());
		
		String sql = "SELECT coalesce(LT_SampleRegistrationLine_ID,0) FROM LT_SampleRegistration "
				+ "where  LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
		int count1 =DB.getSQLValue(get_TrxName(), sql);
		
		if(count1<=0) {
			m_processMsg=" No Line found.";
			return DocAction.STATUS_Invalid;
		}
		
		setProcessed(true);
		setProcessing(true);
		//save();    
		//
		sql = "UPDATE LT_SampleRegistration SET Processed='Y' WHERE LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
		int no = DB.executeUpdate(sql.toString(), get_TrxName());  
		try{
			sql = "UPDATE LT_Receiving SET Processed='Y' WHERE LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
			no = DB.executeUpdate(sql.toString(), get_TrxName());  
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		
		try{
			sql = "UPDATE LT_Inline SET Processed='Y' WHERE LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
			no = DB.executeUpdate(sql.toString(), get_TrxName()); 
		}
		catch (Exception e) {
			// TODO: handle exception
		}
		try{
			sql = "UPDATE LT_Supplier SET Processed='Y' WHERE LT_SampleRegistration_ID = "+getLT_SampleRegistration_ID();
			no = DB.executeUpdate(sql.toString(), get_TrxName()); 
		}
		catch (Exception e) {
			// TODO: handle exception
		}

		//=================create IU
		if(getSampleType().compareTo("1")==0 ) {
			int lT_receiving_ID=Integer.valueOf(getLT_SampleRegistrationLine_ID().intValue());
			X_LT_Receiving LT_Receiving=new X_LT_Receiving(Env.getCtx(), lT_receiving_ID, get_TrxName());
			
			int InOut_ID=LT_Receiving.getM_InOut_ID();
			int InOutLine_ID=LT_Receiving.getM_InOutLine_ID();
			MInOut mInOut=new MInOut(Env.getCtx(),InOut_ID , null);
			MInOutLine mInOutln=new MInOutLine(Env.getCtx(),InOutLine_ID , get_TrxName());
			int c_doctype_id =getIUIDocType();
			boolean isSalesOrderCreated = false;
			
			if (LT_Receiving.getSampleQty().compareTo(Env.ZERO) == 1) {
				/*
				 * 
				 * //=====================check inventory====================== BigDecimal
				 * avalQty=getavalqty(LT_Receiving.getM_Product_ID(),LT_Receiving.
				 * getM_AttributeSetInstance_ID() ,mInOutln.getM_Locator_ID());
				 * 
				 * 
				 * if( LT_Receiving.getSampleQty().compareTo(avalQty) == 1) {
				 * 
				 * m_processMsg=" Qty not found"; return DocAction.STATUS_Invalid; }
				 * 
				 * //==========================================
				 * 
				 * MInventory mInventory=new MInventory(Env.getCtx(), 0, get_TrxName());
				 * mInventory.setAD_Org_ID(getAD_Org_ID());
				 * mInventory.setC_BPartner_ID(mInOut.getC_BPartner_ID());
				 * mInventory.setM_Warehouse_ID(mInOut.getM_Warehouse_ID());
				 * mInventory.setMovementDate(getDate1());
				 * mInventory.setC_DocType_ID(c_doctype_id);
				 * 
				 * mInventory.setDocAction(mInventory.DOCACTION_Complete);
				 * mInventory.setIsApproved(true);
				 * mInventory.setDescription("for sample reg: "+getDocumentNo());
				 * mInventory.setProcessed(false);
				 * 
				 * boolean isSaveSO=mInventory.save(); int mInventory_ID=mInventory.get_ID();
				 * 
				 * if(!isSaveSO) { m_processMsg=" Internal Use Not Saved ."; return
				 * DocAction.STATUS_Invalid; } else { String sms=""; isSalesOrderCreated=true;
				 * mInventory_ID=mInventory.get_ID(); } boolean isSave_mInventoryLine=false; int
				 * C_Charge_ID = getCharge("QC Testing"); if(isSalesOrderCreated ){
				 * isSave_mInventoryLine=false; MInventoryLine mInventoryLine=new
				 * MInventoryLine(Env.getCtx(),0,get_TrxName());
				 * mInventoryLine.setM_Inventory_ID(mInventory_ID);
				 * mInventoryLine.setInventoryType("C");
				 * mInventoryLine.setAD_Org_ID(getAD_Org_ID());
				 * mInventoryLine.setM_Product_ID(LT_Receiving.getM_Product_ID());
				 * mInventoryLine.setM_AttributeSetInstance_ID(LT_Receiving.
				 * getM_AttributeSetInstance_ID());
				 * 
				 * mInventoryLine.setQtyInternalUse(LT_Receiving.getSampleQty());
				 * mInventoryLine.setLine(10);
				 * mInventoryLine.setM_Locator_ID(mInOutln.getM_Locator_ID());
				 * mInventoryLine.setC_Charge_ID(C_Charge_ID); //charge_id);
				 * mInventoryLine.setDescription("Doc : "+mInventory.getDocumentNo());
				 * mInventoryLine.setProcessed(false);
				 * 
				 * isSave_mInventoryLine=mInventoryLine.save();
				 * 
				 * if(!isSave_mInventoryLine) { m_processMsg=" Internal Use Line Not Saved";
				 * return DocAction.STATUS_Invalid; } else {
				 * 
				 * } }
				 * 
				 * if(mInventory_ID >0 && isSave_mInventoryLine) {
				 * mInventory.setDocAction(mInventory.DOCACTION_Complete); boolean
				 * isProcessed=false;
				 * isProcessed=mInventory.processIt(mInventory.DOCACTION_Complete);
				 * if(!isProcessed) {
				 * m_processMsg="\n<font color=red size=3>Error : Internal Use :"+mInventory.
				 * getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
				 * "The reason May be:"+Msg.translate(Env.getCtx(),mInventory.getProcessMsg())
				 * +"\n Please Contact System Admin\n"; return DocAction.STATUS_Invalid; } else
				 * { //info="Internal Use No : : "+internalUseDocNo_str+ " \n";
				 * if(!mInventory.save()) {
				 * m_processMsg="\n<font color=red size=3>Error : Internal Use :"+mInventory.
				 * getDocumentNo()+" Not Saved & Not Completed.\n"+"" +
				 * "The reason May be:"+Msg.translate(Env.getCtx(),mInventory.getProcessMsg())
				 * +"\n Please Contact System Admin\n"; return DocAction.STATUS_Invalid; }else {
				 * setM_Inventory_ID(mInventory.get_ID()); } } }
				 */}						
		}		
		//====================
		
		
		//	User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}
		//
		setProcessed(true);
		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;
	
	}

	@Override
	public boolean voidIt() {

		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;
		
		if (DOCSTATUS_Closed.equals(getDocStatus())
				|| DOCSTATUS_Reversed.equals(getDocStatus())
				|| DOCSTATUS_Voided.equals(getDocStatus()))
		{
			m_processMsg = "Document Closed: " + getDocStatus();
			setDocAction(DOCACTION_None);
			return false;
		}
				
		//=======check annalysis for MRN
		//if(getSampleType().equals("1") ) {
			//========================
			//check analysis
			String sql = "SELECT COUNT(*) FROM LT_Analysis where LT_SampleRegistration_ID="+getLT_SampleRegistration_ID();
			int count =DB.getSQLValue(get_TrxName(), sql);
			
			if(count>0){
				/*
				m_processMsg = " Cannot voided .Analysis exist" ;
				return false;
				*/
				
				//===========inactive analysis
				boolean iscommit = inactiveAnalysis();
				if(!iscommit) {
					m_processMsg="\n<font color=red size=3>Error : Analysis Not voided.\n" 
							;
					return false;
				}
				//end 				
			}else {
				
				//=============void iu
				if(getM_Inventory_ID() > 0) {
					MInventory mInventory=new MInventory(Env.getCtx(), getM_Inventory_ID(), get_TrxName());
					mInventory.setDocAction(mInventory.DOCACTION_Void);
					boolean isProcessed=false;
					isProcessed=mInventory.processIt(mInventory.DOCACTION_Void);
					if(!isProcessed)
					{	
						m_processMsg="\n<font color=red size=3>Error : Internal Use :"+mInventory.getDocumentNo()+" Not voided.\n"+"" +
						"The reason May be:"+Msg.translate(Env.getCtx(),mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
						return false;
					}
					else
					{
						//info="Internal Use No : : "+internalUseDocNo_str+ " \n";
						if(!mInventory.save()) {
							m_processMsg="\n<font color=red size=3>Error : Internal Use :"+mInventory.getDocumentNo()+" Not voided.\n"+"" +
									"The reason May be:"+Msg.translate(Env.getCtx(),mInventory.getProcessMsg())+"\n Please Contact System Admin\n";
							return false;
						}else {
						}						
					}	
				}								
				//end
				
			}	
		//}	
		//====================
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;		
		
		setProcessed(true);
		setDocStatus(DOCSTATUS_Voided);
		setDocAction(DOCACTION_None);

		return true;
	
	}

	
	@Override
	public boolean closeIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;
		
		setDocAction(DOCACTION_None);

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		return true;
	}

	@Override
	public boolean reverseCorrectIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;
		
		//FR [ 1866214 ]
		boolean retValue = true;
				//reverseIt();
		
		if (retValue) {
			// After reverseCorrect
			m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSECORRECT);
			if (m_processMsg != null)
				return false;		
		}
		
		return retValue;
	}

	@Override
	public boolean reverseAccrualIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;
		
		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;
				
		return false;
	}

	@Override
	public boolean reActivateIt() {
		if (log.isLoggable(Level.INFO)) log.info(toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;	
				
		setProcessed(false);
		if (reverseCorrectIt())
			return true;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this,ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;		
		return false;
	}

	@Override
	public String getSummary() {
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		//	: Total Lines = 123.00 (#1)
		//	 - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}

	@Override
	public String getDocumentInfo() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public File createPDF() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getProcessMsg() {
		return m_processMsg;
	}

	@Override
	public int getDoc_User_ID() {
		return getCreatedBy();
	}

	@Override
	public int getC_Currency_ID() {
		// TODO Auto-generated method stub
		return 322;
	}

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}
	
	/**
	 * 	Document Status is Complete or Closed
	 *	@return true if CO, CL or RE
	 */
	public boolean isComplete()
	{
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds) 
			|| DOCSTATUS_Closed.equals(ds)
			|| DOCSTATUS_Reversed.equals(ds);
	}	//	isComplete

	
	/**
	 *  [OPTIONAL] A nice string representation for your object
	 *  @return String representation
	 */
	
	private int getIUIDocType() {

		int C_DocType_ID = 0;

		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType " + " where docbasetype in ('MMI') "
				+ " and name like '%Internal Use Inventory%' " + "and ad_client_id=" + AD_Client_ID // ARR
				+ " order by name ";

		ResultSet rs = null;
		PreparedStatement pstmt = null;

		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs = pstmt.executeQuery();
			if (rs.next()) {

				C_DocType_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}

		return C_DocType_ID;

	}

	private int getCharge(String name){
		
		int C_Charge_ID=0;
		
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
				
		String sql = " Select C_Charge_ID from C_Charge where ad_client_ID="+AD_Client_ID
				+ " and name = '"+name+"' ";

		try
		{
			PreparedStatement pstmt1 = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt1.executeQuery();
			while (rs.next())
			{
				C_Charge_ID = rs.getInt(1);
			}
			rs.close();
			pstmt1.close();
		}
		catch (SQLException e)
		{
			System.out.println("exp::"+e.getMessage());
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return C_Charge_ID;
	}
	
	
	private BigDecimal getavalqty(int prodID,int attribute_id,int locator_id){
		
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal aval_qty=Env.ZERO;
		
		sql = new StringBuffer("");
		sql.append(
					"SELECT  sum(s.qtyonhand) AS avlQty"
					+ "   FROM M_StorageOnHand s   "+
					"WHERE "+
						" s.M_Locator_ID = "+ locator_id  +
						" AND  s.M_Product_ID =" + prodID+ 
						" AND s.M_AttributesetInstance_ID = "+ attribute_id
						);			
		
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if(rs.getBigDecimal(1) != null)
						aval_qty=rs.getBigDecimal(1);
				}
				
			rs.close();
			pstmt.close();
			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, sql.toString(), ex);
			}				

			return aval_qty;
	}
	
	/*
	 * by ayesha @24Aug2023
	 */
	private boolean inactiveAnalysis() {
		boolean iscommit = true;
		ArrayList analysisList = new ArrayList();
		
		String sql = "SELECT LT_Analysis_ID"
				+ " FROM LT_Analysis where LT_SampleRegistration_ID="+getLT_SampleRegistration_ID();

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = DB.prepareStatement (sql, get_TrxName());
            rs = pstmt.executeQuery();
            while (rs.next()) {
            	analysisList.add(rs.getInt(1));            	            	
            }
        } // try
        catch (SQLException ex)
        {
            throw new DBException(ex);
        }
        finally {
            DB.close(rs, pstmt);
            rs = null; pstmt = null;
        } 
		
        
        for(int i =0; i < analysisList.size(); i++) {
        	int rec_ID = (Integer) analysisList.get(i);
        	MAnalysis analysis = new MAnalysis(Env.getCtx(), rec_ID, get_TrxName());
        	analysis.setIsActive(false);
        	if(!analysis.save()) {
        		iscommit= false;
        	}        	
        }
        return iscommit;
	}
	//end
}
