package org.sysnova.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.exceptions.PeriodClosedException;
import org.compiere.model.MAcctSchema;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MPeriod;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.Query;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;

public class MPaymentInovice extends X_T_PaymentInovice implements DocAction {

	private static final long serialVersionUID = 1L;

	public MPaymentInovice(Properties ctx, int T_PaymentInovice_ID, String trxName) {
		super(ctx, T_PaymentInovice_ID, trxName);
		// TODO Auto-generated constructor stub
	}

	public MPaymentInovice(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
		// TODO Auto-generated constructor stub
	}

	/**
	 * Before Save
	 * 
	 * @param newRecord new
	 * @return true
	 */
	@Override
	protected boolean beforeSave(boolean newRecord) {
		//System.out.println("test MCMReceive");
		return true;
	} // beforeSave

	/**
	 * After Save
	 * 
	 * @param newRecord new
	 * @param success   success
	 * @return success
	 */
	@Override
	protected boolean afterSave(boolean newRecord, boolean success) {
		if (!success)
			return success;
		//
		
		//
		return true;
	} // afterSave

	/** Process Message */
	protected String m_processMsg = null;
	/** Just Prepared Flag */
	protected boolean m_justPrepared = false;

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

		//'APP','ARR'
		if (getC_DocType().getDocBaseType().equals("APP") || getC_DocType().getDocBaseType().equals("ARR")) {
			MPaymentInoviceLine[] lines = getLines(false);
			if (lines.length == 0) {
				m_processMsg = "@NoLines@";
				return DocAction.STATUS_Invalid;
			}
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

		// update ispaid of invoice
		MPaymentInoviceLine[] lines = getLines(false);
		for (MPaymentInoviceLine line : lines) {
			// check valid amount for payment
			int C_Invoice_ID = (Integer) line.getC_Invoice_ID();
			MInvoiceExt inv = new MInvoiceExt(Env.getCtx(), C_Invoice_ID, get_TrxName());

			BigDecimal payAmt = inv.getTotalLines();
			BigDecimal paidAmt = inv.getPaidAmt();
			if (paidAmt == null)
				paidAmt = Env.ZERO;
			BigDecimal FinalpayAmt = payAmt.subtract(paidAmt);

			BigDecimal actualpayAmt = paidAmt.add(line.getAmount());

			if (actualpayAmt.compareTo(payAmt) == 0) {
				inv.setIsPaid(true);
				if (!inv.save()) {
					m_processMsg = "Invoice Paid option not updated.";
					return DocAction.STATUS_Invalid;
				}
			}
		}
		
		if(getT_VDS_ID() > 0) {
			X_T_VDS vds = new X_T_VDS(Env.getCtx(), getT_VDS_ID(), get_TrxName());
			vds.setIsPaid(true);
			vds.saveEx();
		}

		//
		if(getNoteNo()>=58 && getNoteNo()<=64) {

			set_ValueOfColumn("DescriptionURL", "https://challanverification.finance.gov.bd/echalan/details.php?challanNo="+getTrackingNo());

		}

		// Implicit Approval
		if (!isApproved())
			approveIt();
		if (log.isLoggable(Level.INFO))
			log.info(toString());

		// User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null) {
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

		if (log.isLoggable(Level.INFO))
			log.info(toString());

		if (DOCSTATUS_Closed.equals(getDocStatus()) || DOCSTATUS_Reversed.equals(getDocStatus())
				|| DOCSTATUS_Voided.equals(getDocStatus())) {
			m_processMsg = "Document Closed: " + getDocStatus();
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
			boolean accrual = false;
			try {
				MPeriod.testPeriodOpen(getCtx(), getDateAcct(), getC_DocType_ID(), getAD_Org_ID());
			} catch (PeriodClosedException e) {
				accrual = true;
			}

			if (accrual)
				return reverseAccrualIt();
			else
				return reverseCorrectIt();
		}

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

		return true;
	}

	@Override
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

		return false;
	}

	@Override
	public String getSummary() {
		StringBuilder sb = new StringBuilder();
		sb.append(getDocumentNo());
		// - Description
		if (getDescription() != null && getDescription().length() > 0)
			sb.append(" - ").append(getDescription());
		return sb.toString();
	}

	@Override
	public String getDocumentInfo() {
		MDocType dt = MDocType.get(getC_DocType_ID());
		StringBuilder msgreturn = new StringBuilder().append(dt.getNameTrl()).append(" ").append(getDocumentNo());
		return msgreturn.toString();
	}

	@Override
	public File createPDF() {
		try {
			StringBuilder msgfile = new StringBuilder().append(get_TableName()).append(get_ID()).append("_");
			File temp = File.createTempFile(msgfile.toString(), ".pdf");
			return createPDF(temp);
		} catch (Exception e) {
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	}

	/**
	 * Create PDF file
	 * 
	 * @param file output file
	 * @return not implemented, always return null
	 */
	public File createPDF(File file) {
		return null;
	} // createPDF

	@Override
	public String getProcessMsg() {
		return m_processMsg;
	}

	@Override
	public int getDoc_User_ID() {
		// TODO Auto-generated method stub
		return getCreatedBy();
	}

	@Override
	public int getC_Currency_ID() {
		MClient client = MClient.get(getCtx(), getAD_Client_ID());
		MAcctSchema as = client.getAcctSchema();
		return as.getC_Currency_ID();
	}

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return Env.ZERO;
	}

	/** Lines */
	protected MPaymentInoviceLine[] m_lines = null;

	/**
	 * Get Lines
	 * 
	 * @param requery true to requery from DB
	 * @return array of lines
	 */
	public MPaymentInoviceLine[] getLines(boolean requery) {
		if (m_lines != null && !requery) {
			set_TrxName(m_lines, get_TrxName());
			return m_lines;
		}
		//
		List<MPaymentInoviceLine> list = new Query(getCtx(), I_T_PaymentInoviceLine.Table_Name,
				"T_PaymentInovice_ID = ?", get_TrxName()).setParameters(get_ID())
				.setOrderBy(MPaymentInoviceLine.COLUMNNAME_T_PaymentInoviceLine_ID).list();
		m_lines = list.toArray(new MPaymentInoviceLine[list.size()]);
		return m_lines;
	} // getLines

}
