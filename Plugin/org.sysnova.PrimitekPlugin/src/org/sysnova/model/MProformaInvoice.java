package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.ResultSet;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.exceptions.PeriodClosedException;
import org.compiere.model.I_M_InOutLine;
import org.compiere.model.MAccount;
import org.compiere.model.MDocType;
import org.compiere.model.MInOutLine;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MTree_Base;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.compiere.util.Util;

public class MProformaInvoice extends X_T_ProformaInvoice implements DocAction {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public MProformaInvoice(Properties ctx, int T_ProformaInvoice_ID, String trxName) {
		super(ctx, T_ProformaInvoice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MProformaInvoice(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	//
	@Override
	protected boolean beforeSave(boolean newRecord) {

		if(getM_Requisition_ID() > 0) {
			String extq ="";
			
			if(getT_ProformaInvoice_ID() > 0) {
				extq = " and pi.T_ProformaInvoice_ID != "+getT_ProformaInvoice_ID()+" ";
			}
			String sql = "select 1 from T_ProformaInvoice pi where pi.M_Requisition_ID = "+getM_Requisition_ID()
						+" and pi.isactive ='Y' "
						+extq
						+ " ";
			
			int rec_ID = DB.getSQLValue(get_TrxName(), sql);
			
			if(rec_ID > 0) {
				log.saveError("FillMandatory", "Requisition already exists in another PI.");
				return false;
			}
		}
		return true;
	} // beforeSave

	/**
	 * After Save. Insert - create tree
	 * 
	 * @param newRecord insert
	 * @param success   save success
	 * @return true if saved
	 */
	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		if (!success)
			return success;
		if (newRecord) {
			if (getM_Requisition_ID() > 0) {
				//
				MRequisitionExt req = new MRequisitionExt(Env.getCtx(), getM_Requisition_ID(), get_TrxName());
				MRequisitionLine[] lines = req.getLines();
				for (int i = 0; i < lines.length; i++) {
					MRequisitionLineExt line = new MRequisitionLineExt(Env.getCtx(), lines[i].get_ID(), get_TrxName());
					MProductExt product = new MProductExt(Env.getCtx(), line.getM_Product_ID(), get_TrxName());

					MProformaInvoiceLine piln = new MProformaInvoiceLine(Env.getCtx(), 0, get_TrxName());
					piln.setT_ProformaInvoice_ID(getT_ProformaInvoice_ID());
					piln.setM_RequisitionLine_ID(line.get_ID());
					piln.setM_Product_ID(product.get_ID());
					piln.setC_UOM_ID(product.getC_UOM_ID());
					piln.setQtyOrdered(line.getQty());
					piln.setPrice(line.getPriceActual());
					piln.setC_Activity_ID(line.getC_Activity_ID());
					piln.setUser1_ID(line.getUser1_ID());
					piln.setTotalAmt(line.getQty().multiply(line.getPriceActual()));
					//
					piln.setUser2_ID(req.getUser2_ID());
					//
					if (!piln.save()) {
						log.saveError("FillMandatory", "Line from Requisition not saved.");
						return false;
					}
				}
				//
			}
		}
		return true;
	} // afterSave

	//
	/** Process Message */
	protected String m_processMsg = null;

	@Override
	public boolean processIt(String processAction) throws Exception {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	}

	@Override
	public boolean unlockIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		setProcessing(false);
		return true;
	}

	@Override
	public boolean invalidateIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		setDocAction(DOCACTION_Prepare);
		return true;
	}

	@Override
	public String prepareIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		if (!DOCACTION_Complete.equals(getDocAction()))
			setDocAction(DOCACTION_Complete);
		return DocAction.STATUS_InProgress;
	}

	@Override
	public boolean approveIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		setIsApproved(true);
		return true;
	}

	@Override
	public boolean rejectIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		setIsApproved(false);
		return true;
	}

	protected boolean m_justPrepared = false;

	@Override
	public String completeIt() {
		// Re-Check
		if (!m_justPrepared) {
			String status = prepareIt();
			m_justPrepared = false;
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		if (getC_DocType_ID() <= 0) {
			m_processMsg = "No doctype found";
			return DocAction.STATUS_Invalid;
		}

		String sql = "SELECT count(*)" + " FROM T_ProformaInvoiceLine where  T_ProformaInvoice_ID = "
				+ getT_ProformaInvoice_ID() + " and isactive ='Y' ";
		int count1 = DB.getSQLValue(get_TrxName(), sql);

		if (count1 <= 0) {
			m_processMsg = "No Proforma Invoice Line found";
			return DocAction.STATUS_Invalid;
		}

		// User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null) {
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		//
		/*
		 * it will be created when PO is generated //===================create LC
		 * boolean iscreated = createLCRecord();
		 * 
		 * if(!iscreated) { m_processMsg =m_processMsg+" LC Record not created "; return
		 * DocAction.STATUS_Invalid; } //end
		 */

		setProcessed(true);
		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;
	}

	@Override
	public boolean voidIt() {

		if (log.isLoggable(Level.INFO))
			log.info(toString());

		if (DOCSTATUS_Closed.equals(getDocStatus()) || DOCSTATUS_Reversed.equals(getDocStatus())
				|| DOCSTATUS_Voided.equals(getDocStatus())) {
			m_processMsg = "Document Closed: " + getDocStatus();
			setDocAction(DOCACTION_None);
			return false;
		}

		// Not Processed
		if (DOCSTATUS_Drafted.equals(getDocStatus()) || DOCSTATUS_Invalid.equals(getDocStatus())
				|| DOCSTATUS_InProgress.equals(getDocStatus()) || DOCSTATUS_Approved.equals(getDocStatus())
				|| DOCSTATUS_NotApproved.equals(getDocStatus())) {
			// Before Void
			m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_VOID);
			if (m_processMsg != null)
				return false;

		} else {

		}

		//
		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;

		setProcessed(true);
		setDocAction(DOCACTION_None);
		return true;

	}

	@Override
	public boolean closeIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		setDocAction(DOCACTION_None);

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;
		return true;
	}

	@Override
	public boolean reverseCorrectIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// m_processMsg = info.toString();
		return true;
	}

	@Override
	public boolean reverseAccrualIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());

		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// m_processMsg = info.toString();
		return true;
	}

	public boolean reActivateIt() {
		if (log.isLoggable(Level.INFO))
			log.info(toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		setDocAction(DOCACTION_Complete);
		setProcessed(false);

		return true;
	}

	@Override
	public String getSummary() {
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		// : Total Lines = 123.00 (#1)
		// - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}

	@Override
	public String getDocumentInfo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());
		return dt.getNameTrl() + " " + getDocumentNo();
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
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}

	// ===========by ayesha

	/**************************************************************************
	 * Get Lines of MProformaInvoice
	 * 
	 * @param whereClause where clause or null (starting with AND)
	 * @param orderClause order clause
	 * @return lines
	 */
	protected MProformaInvoiceLine[] m_lines = null;

	public MProformaInvoiceLine[] getLines(String whereClause, String orderClause) {
		// red1 - using new Query class from Teo / Victor's MDDOrder.java implementation
		StringBuilder whereClauseFinal = new StringBuilder(
				MProformaInvoiceLine.COLUMNNAME_T_ProformaInvoice_ID + "=? ");
		if (!Util.isEmpty(whereClause, true))
			whereClauseFinal.append(whereClause);
		if (orderClause.length() == 0)
			orderClause = MProformaInvoiceLine.COLUMNNAME_Line;
		//
		List<MProformaInvoiceLine> list = new Query(getCtx(), MProformaInvoiceLine.Table_Name,
				whereClauseFinal.toString(), get_TrxName()).setParameters(get_ID()).setOrderBy(orderClause).list();
		//
		m_lines = new MProformaInvoiceLine[list.size()];
		list.toArray(m_lines);
		return m_lines;
	} // getLines
		//

	public static final String COLUMNNAME_M_Requisition_ID = "M_Requisition_ID";

	public void setM_Requisition_ID(int M_Requisition_ID) {
		if (M_Requisition_ID < 1)
			set_Value(COLUMNNAME_M_Requisition_ID, null);
		else
			set_Value(COLUMNNAME_M_Requisition_ID, Integer.valueOf(M_Requisition_ID));
	}

	public int getM_Requisition_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_M_Requisition_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	//
	 public static final String COLUMNNAME_GrandTotal = "GrandTotal";
 	public void setGrandTotal (BigDecimal GrandTotal)
	{
		set_ValueNoCheck (COLUMNNAME_GrandTotal, GrandTotal);
	}
	public BigDecimal getGrandTotal()
	{
		BigDecimal bd = (BigDecimal)get_Value(COLUMNNAME_GrandTotal);
		if (bd == null)
			 return Env.ZERO;
		return bd;
	}
	//
	// end
}
