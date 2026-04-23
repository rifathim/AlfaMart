package org.sysnova.model;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.sql.ResultSet;

import org.sysnova.model.X_LT_Receiving;
import org.compiere.model.MProduct;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MReceiving extends X_LT_Receiving{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 6646559328650357847L;
	private static final int LT_Receiving_ID = 0;
	private static final int M_Product_ID = 0;
	/**	Static Logger	*/
	private static CLogger	s_log	= CLogger.getCLogger (MReceiving.class);
	
	/**
	 *  Create & Load existing Persistent Object
	 *  @param ctx context
	 *  @param XX_Material_ID  The unique ID of the object
	 *  @param trxName transaction name
	 */
	public MReceiving(Properties ctx, int LT_Receiving_ID, String trxName) {
		super(ctx, LT_Receiving_ID, trxName);
		
	}

	/**
	 *  Create & Load existing Persistent Object.
	 *  @param ctx context
	 *  @param rs optional - load from current result set position (no navigation, not closed)
	 *  	if null, a new record is created.
	 *  @param trxName transaction name
	 */
	public MReceiving(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// other initializations here
	}
	
	
	public static MReceiving get(Properties ctx, int LT_Receiving_ID, int M_Product_ID) {
		MReceiving retValue = null;
	    String sql = "SELECT * FROM LT_Receiving WHERE LT_Receiving_ID=? AND M_Product_ID=?";
	    PreparedStatement pstmt = null;
	       try {
	            pstmt = DB.prepareStatement (sql, null);
	            pstmt.setInt(1, LT_Receiving_ID);
	            pstmt.setInt(2, M_Product_ID);
	            final ResultSet rs = pstmt.executeQuery ();
	            if (rs.next ()){
	               retValue = new MReceiving(ctx, rs, null);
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
		//if(SampleQty.compareTo(Env.ZERO)!=1){
		if(SampleQty.compareTo(Env.ZERO)<0){
			//System.out.println("test "+SampleQty.compareTo(Env.ZERO));
			log.saveError("Error", "Sample Quantity should be Zero or greater then Zero");
			return false;
		}
		
		int count;
		String sql = "SELECT COUNT(*) FROM LT_Receiving where LT_SampleRegistration_ID="+getLT_SampleRegistration_ID();
		count =DB.getSQLValue(get_TrxName(), sql);
		
		if(count>0){
			return false;
		}
		//================for partial qc by ayesha
		if(getT_InOutLine_ID()<=0) {
			if(getM_InOutLine_ID() <= 0) {
				log.saveError("FillMandatory"," No MRN Line/GRN Line Found.");
				return false;			
			}
		}
		
		if(getM_InOutLine_ID() <= 0) {			
			if(getT_InOutLine_ID() <= 0) {
				log.saveError("FillMandatory"," No MRN Line/GRN Line Found.");
				return false;			
			}			
		}
				
		if(getT_InOutLine_ID() > 0) {
		BigDecimal MRNQty = Env.ZERO;		
		BigDecimal MovementQty = Env.ZERO;
		BigDecimal ActualRcvQty = Env.ZERO;
		BigDecimal ReturnQty = Env.ZERO;
		BigDecimal QtyReject = Env.ZERO;
		BigDecimal actualMRNQty =Env.ZERO;	
		BigDecimal MRNQtyinReciving =Env.ZERO;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		
		MRNQty = getMRNQty();
			
		if(MRNQty ==null) {
			log.saveError("FillMandatory"," No MRN Qty Found.");
			return false;
		}		
		if( MRNQty.compareTo(Env.ZERO)<=0) {						
			log.saveError("FillMandatory"," No MRN Qty Found.");
			return false;
		}
		
		if(SampleQty.compareTo(MRNQty) == 1) {
			log.saveError("FillMandatory"," SampleQty cannot be greater than MRN Qty.");
			return false;
		}
		
		sql =" Select M_Product_ID, M_AttributeSetInstance_ID, MovementQty,ActualRcvQty,"
				+ " ReturnQty, QtyReject  "
				+ " from t_inoutline ml" +
				" where  ml.t_InOutLine_ID="+getT_InOutLine_ID()+"";
		
		try
		{
			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				MovementQty = rs.getBigDecimal(3);
				 ActualRcvQty = rs.getBigDecimal(4);
				 ReturnQty = rs.getBigDecimal(5);
				 QtyReject =rs.getBigDecimal(6);
			}
			else{
				log.saveError("FillMandatory"," No MRN Qty Found.");
				return false;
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
				
		PreparedStatement pstmt2 = null;
		ResultSet rs2 = null;
		
		sql =" Select coalesce(sum(MRNQty),0)  "
				+ " from LT_Receiving r" +
				" where  r.t_InOutLine_ID="+getT_InOutLine_ID()+"";
		
		try
		{
			pstmt2 = DB.prepareStatement(sql, null);
			rs2 = pstmt2.executeQuery();
			if (rs2.next())
			{
				MRNQtyinReciving = rs2.getBigDecimal(1);				 
			}
			else{
				log.saveError("FillMandatory"," No MRN Qty Found.");
				return false;
			}
		}
		catch (Exception e){
			log.severe("main - " + e);
		}
		finally
		{ 
			DB.close(rs2, pstmt2);
			rs2 = null; pstmt2 = null; 
		} 
		/*
		
		if(QtyReject !=null && QtyReject.compareTo(Env.ZERO)==1)
		{
			actualMRNQty=QtyReject.subtract(ReturnQty);	
			
		}else {
			BigDecimal AlreadyrcvQty = ActualRcvQty.add(ReturnQty);//.add(MRNQtyinReciving);
			actualMRNQty = 	MovementQty.subtract(AlreadyrcvQty);				
		}
		*/	
		BigDecimal AlreadyrcvQty = ActualRcvQty.add(ReturnQty);//.add(MRNQtyinReciving);
		if(AlreadyrcvQty.compareTo(Env.ZERO) <=0) {
			AlreadyrcvQty=MRNQtyinReciving;
		}
		actualMRNQty = 	MovementQty.subtract(AlreadyrcvQty);
		if(actualMRNQty.compareTo(Env.ZERO)<1) {			
			//actualMRNQty = 	MovementQty.subtract(MRNQtyinReciving);					
		}	
		if(QtyReject.compareTo(MovementQty)==0) {
			actualMRNQty= QtyReject;
		}				
		if(actualMRNQty.compareTo(MRNQty)<0) {			
			log.saveError("FillMandatory"," Enter Correct MRN Qty.");
			return false;
		}	
		
		//==================check prev sampleReg record
		PreparedStatement pstmt3 = null;
		ResultSet rs3 = null;
		String status="";
		int prev_LT_SampleRegistration_ID=0;
		sql =" Select s.LT_SampleRegistration_ID, a.Status   "
				+ " from LT_SampleRegistration s "
				+ " join LT_Receiving r on(r.LT_SampleRegistration_ID =s.LT_SampleRegistration_ID) "
				+ " left join LT_Analysis a on (a.LT_SampleRegistration_ID =s.LT_SampleRegistration_ID) " +
				" where  r.t_InOutLine_ID="+getT_InOutLine_ID()+""
						//+ " Order by a.Status"
						+ " Order by s.LT_SampleRegistration_ID  desc ";
		
		try
		{
			pstmt3 = DB.prepareStatement(sql, null);
			rs3 = pstmt3.executeQuery();
			if (rs3.next())
			{
				status = rs3.getString(2);
				prev_LT_SampleRegistration_ID= rs3.getInt(1);
			}
			else{
				//log.saveError("FillMandatory"," No MRN Qty Found.");
				//return false;
			}
		}
		catch (Exception e){
			log.severe("main - " + e);
		}
		finally
		{ 
			DB.close(rs3, pstmt3);
			rs3 = null; pstmt3 = null; 
		} 
		
		if(prev_LT_SampleRegistration_ID >0) {
			
			if(status ==null) {
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), prev_LT_SampleRegistration_ID, null);
				log.saveError("Error"," Sample Reg. ["+samreg.getDocumentNo()+"] not completed yet. ");
				return false;
				
			}
			if(status.isEmpty() || status.isBlank()) {
				X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), prev_LT_SampleRegistration_ID, null);
				log.saveError("Error"," Sample Reg. ["+samreg.getDocumentNo()+"] with Selected MRN Line not completed yet. ");
				return false;
				
			}
		}
		//================for partial qc by ayesha end
		
		}else {

			BigDecimal MRNQty = Env.ZERO;		
			BigDecimal MovementQty = Env.ZERO;
			//BigDecimal ActualRcvQty = Env.ZERO;
			//BigDecimal ReturnQty = Env.ZERO;
			//BigDecimal QtyReject = Env.ZERO;
			///BigDecimal actualMRNQty =Env.ZERO;	
			//BigDecimal MRNQtyinReciving =Env.ZERO;
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			
			MRNQty = getMRNQty();
				
			if(MRNQty ==null) {
				log.saveError("FillMandatory"," No MRN Qty Found.");
				return false;
			}		
			if( MRNQty.compareTo(Env.ZERO)<=0) {						
				log.saveError("FillMandatory"," No MRN Qty Found.");
				return false;
			}
			
			if(SampleQty.compareTo(MRNQty) == 1) {
				log.saveError("FillMandatory"," SampleQty cannot be greater than MRN Qty.");
				return false;
			}
			
			sql =" Select M_Product_ID, M_AttributeSetInstance_ID, MovementQty"
					+ " from m_inoutline ml" +
					" where  ml.m_InOutLine_ID="+getM_InOutLine_ID()+"";
			
			try
			{
				pstmt = DB.prepareStatement(sql, null);
				rs = pstmt.executeQuery();
				if (rs.next())
				{
					MovementQty = rs.getBigDecimal(3);					
				}
				else{
					log.saveError("FillMandatory"," No MRN Qty Found.");
					return false;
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
			if( MRNQty.compareTo(MovementQty) == 1) {						
				log.saveError("FillMandatory"," MRN Qty cannot be greater than movement qty.");
				return false;
			}
			
			//==================check prev sampleReg record
			PreparedStatement pstmt3 = null;
			ResultSet rs3 = null;
			String status="";
			int prev_LT_SampleRegistration_ID=0;
			sql =" Select s.LT_SampleRegistration_ID, a.Status   "
					+ " from LT_SampleRegistration s "
					+ " join LT_Receiving r on(r.LT_SampleRegistration_ID =s.LT_SampleRegistration_ID) "
					+ " left join LT_Analysis a on (a.LT_SampleRegistration_ID =s.LT_SampleRegistration_ID) " +
					" where  r.m_InOutLine_ID="+getM_InOutLine_ID()+""
							//+ " Order by a.Status"
					+" and  (s.docstatus is null or s.docstatus not in('VO')) "
							+ " Order by s.LT_SampleRegistration_ID  desc ";
			
			try
			{
				pstmt3 = DB.prepareStatement(sql, null);
				rs3 = pstmt3.executeQuery();
				if (rs3.next())
				{
					status = rs3.getString(2);
					prev_LT_SampleRegistration_ID= rs3.getInt(1);
				}
				else{
					//log.saveError("FillMandatory"," No MRN Qty Found.");
					//return false;
				}
			}
			catch (Exception e){
				log.severe("main - " + e);
			}
			finally
			{ 
				DB.close(rs3, pstmt3);
				rs3 = null; pstmt3 = null; 
			} 
			
			if(prev_LT_SampleRegistration_ID >0) {
				
				if(status ==null) {
					X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), prev_LT_SampleRegistration_ID, null);
					log.saveError("Error"," Sample Reg. ["+samreg.getDocumentNo()+"] not completed yet. ");
					return false;
					
				}
				if(status.isEmpty() || status.isBlank()) {
					X_LT_SampleRegistration samreg=new X_LT_SampleRegistration(Env.getCtx(), prev_LT_SampleRegistration_ID, null);
					log.saveError("Error"," Sample Reg. ["+samreg.getDocumentNo()+"] with Selected MRN Line not completed yet. ");
					return false;
					
				}
			}
			//================for partial qc by ayesha end						
		}
		
		//===================
   /*
		//==============by ayesha
		int M_Product_ID = getM_Product_ID();
		MProduct product = new MProduct(Env.getCtx(), M_Product_ID, null);
		
		int T_InOut_ID= getT_InOut_ID();
		
		sql = "SELECT coalesce(M_AttributesetInstance_ID,0) "
				+ "  FROM T_InOutLine"
				+ "  where  M_Product_ID="+M_Product_ID+""
						+ " AND T_InOut_ID ="+T_InOut_ID;
		int M_AttributesetInstance_ID =DB.getSQLValue(get_TrxName(), sql);
		
		if(M_AttributesetInstance_ID >0) {
			
			int Receving_M_AttributesetInstance_ID =getM_AttributeSetInstance_ID();
			
			if(Receving_M_AttributesetInstance_ID <=0) {
				
				log.saveError("FillMandatory"," Temporaray MRN Line have Attribute Set Instance. Please select Attribute Set Instance.");
				return false;
			}
			
			String extq ="";
			if(Receving_M_AttributesetInstance_ID >0) {				
				extq= " and (M_AttributesetInstance_ID = "+Receving_M_AttributesetInstance_ID+")";
			}else {
				
				extq= " and (M_AttributesetInstance_ID = "+M_AttributesetInstance_ID+")";
			}
			
			sql = "SELECT COUNT(*) FROM LT_Receiving where"
					+ " T_InOut_ID="+T_InOut_ID
					+" and  M_Product_ID="+M_Product_ID+ extq;
					
			int cnt =DB.getSQLValue(get_TrxName(), sql);
			
			if(cnt>0){
				log.saveError("Error"," Same Record Already Exist");
				return false;
			}
		}		
		//end
		*/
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
		/*
		 * Date 02.06.20012
		 * Crerated : Rifat
		 * Org:		Sysnova Information Systems Limited
		 * 
		 */
		String sql = "UPDATE LT_SampleRegistration "
			+ " SET M_Product_ID="
				+ "(SELECT M_Product_ID FROM LT_Receiving  WHERE LT_Receiving_ID="+ getLT_Receiving_ID() + ") "
			+ "WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		int no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		sql = "UPDATE LT_SampleRegistration "
			+ " SET LT_SampleRegistrationLine_ID="+ getLT_Receiving_ID() 
				//+ "(SELECT LT_Receiving_ID FROM LT_Supplier  WHERE LT_Supplier_ID="+ getLT_Supplier_ID() 
			+ " WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
		
		return success;
	}

	/**
	 * [OPTIONAL] Executed before Delete operation.
	 * @return true if record can be deleted
	 */
	protected boolean beforeDelete ()
	{
		String sql = "UPDATE LT_SampleRegistration "
			+ " SET LT_SampleRegistrationLine_ID=0"
				//+ "(SELECT M_Product_ID FROM LT_Receiving  WHERE LT_Receiving_ID="+ getLT_Receiving_ID() + ") "
			+ "WHERE LT_SampleRegistration_ID=" + getLT_SampleRegistration_ID();
		
		int no = DB.executeUpdate(sql, get_TrxName());
		if (no != 1)
			log.warning("(1) #" + no);
		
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





