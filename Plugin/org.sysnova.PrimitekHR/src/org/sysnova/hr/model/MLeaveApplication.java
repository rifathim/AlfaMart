/******************************************************************************
 * Product: Adempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2006 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software; you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY; without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program; if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
package org.sysnova.hr.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.adempiere.exceptions.AdempiereException;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDocType;
import org.compiere.model.MUser;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.compiere.util.Msg;
import org.sysnova.hr.model.X_HR_History;
import org.sysnova.hr.model.X_T_LeaveApplication;
import org.sysnova.hr.process.HRHistoryProcessing;

/**
 * Requisition Model
 *
 * @author Jorg Janke
 *
 * @author victor.perez@e-evolution.com, e-Evolution http://www.e-evolution.com
 *         <li>FR [ 2520591 ] Support multiples calendar for Org
 * @see http
 *      ://sourceforge.net/tracker2/?func=detail&atid=879335&aid=2520591&group_id
 *      =176962
 * @version $Id: MBillChecking.java,v 1.2 2006/07/30 00:51:05 jjanke Exp $
 * @author red1
 *         <li>FR [ 2214883 ] Remove SQL code and Replace for Query
 * @author Teo Sarca, www.arhipac.ro
 *         <li>FR [ 2744682 ] Requisition: improve error reporting
 */
public class MLeaveApplication extends X_T_LeaveApplication implements DocAction {
	/**
	 * 
	 */
	private static final long serialVersionUID = 898606565778668659L;

	/**
	 * Standard Constructor
	 *
	 * @param ctx               context
	 * @param M_BillChecking_ID id
	 */
	public MLeaveApplication(Properties ctx, int M_LeaveApp_ID, String trxName) {
		super(ctx, M_LeaveApp_ID, trxName);
		if (M_LeaveApp_ID == 0) {
			setDocAction(DocAction.ACTION_Complete); // CO
			setDocStatus(DocAction.STATUS_Drafted); // DR
			setProcessed(false);
		}
	} // MBillChecking

	/**
	 * Load Constructor
	 *
	 * @param ctx context
	 * @param rs  result set
	 */
	public MLeaveApplication(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	} // MBillChecking

	/**
	 * String Representation
	 *
	 * @return info
	 */
	public String toString() {
		StringBuffer sb = new StringBuffer("MLeaveApplication[");
		sb.append(get_ID()).append("-").append(getDocumentNo()).append(",Status=").append(getDocStatus())
				.append(",Action=").append(getDocAction()).append("]");
		return sb.toString();
	} // toString

	/**
	 * Get Document Info
	 *
	 * @return document info
	 */
	public String getDocumentInfo() {
		return Msg.getElement(getCtx(), "M_LeaveApp_ID") + " " + getDocumentNo();
	} // getDocumentInfo

	/**
	 * Create PDF
	 *
	 * @return File or null
	 */
	public File createPDF() {
		try {
			File temp = File.createTempFile(get_TableName() + get_ID() + "_", ".pdf");
			return createPDF(temp);
		} catch (Exception e) {
			log.severe("Could not create PDF - " + e.getMessage());
		}
		return null;
	} // getPDF

	/**
	 * Create PDF file
	 *
	 * @param file output file
	 * @return file if success
	 */
	public File createPDF(File file) {
		return null;
	} // createPDF

	/**
	 * Before Save
	 *
	 * @param newRecord new
	 * @return true
	 */
	protected boolean beforeSave(boolean newRecord) {

		// ===ayesha
		PreparedStatement pstmt = null;
		ResultSet rs1 = null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Timestamp startDate = getLeaving_From();
		StringBuffer sql = new StringBuffer("");
		sql.append("SELECT hr_period_id,startdate,enddate from hr_period where cast('" + startDate
				+ "' as date) between cast(startdate as date) and cast(enddate as date)");
		System.out.println(sql);
		pstmt = DB.prepareStatement(sql.toString(), null);
		try {
			rs1 = pstmt.executeQuery();
			if (rs1.next()) {
				HR_Period_ID = rs1.getInt(1);
				startdate = rs1.getTimestamp(2);
				enddate = rs1.getTimestamp(3);
			}
			rs1.close();
			pstmt.close();

		} catch (SQLException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		if (HR_Period_ID > 0) {

		} else {
			m_processMsg = "No Payroll Period Is Defined";
			return false;
		}
		// end
		return true;
	} // beforeSave

	@Override
	protected boolean beforeDelete() {

		return true;
	}

	/**************************************************************************
	 * Process document
	 *
	 * @param processAction document action
	 * @return true if performed
	 */
	public boolean processIt(String processAction) {
		m_processMsg = null;
		DocumentEngine engine = new DocumentEngine(this, getDocStatus());
		return engine.processIt(processAction, getDocAction());
	} // process

	/** Process Message */
	private String m_processMsg = null;
	/** Just Prepared Flag */
	private boolean m_justPrepared = false;

	/**
	 * Unlock Document.
	 * 
	 * @return true if success
	 */
	public boolean unlockIt() {
		log.info("unlockIt - " + toString());
		setProcessing(false);
		return true;
	} // unlockIt

	/**
	 * Invalidate Document
	 * 
	 * @return true if success
	 */
	public boolean invalidateIt() {
		log.info("invalidateIt - " + toString());
		return true;
	} // invalidateIt

	/**
	 * Prepare Document
	 * 
	 * @return new status (In Progress or Invalid)
	 */
	public String prepareIt() {
		log.info(toString());
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_PREPARE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		// Invalid
		if (getAD_User_ID() == 0) {
			// return DocAction.STATUS_Invalid;
		}

		m_justPrepared = true;
		return DocAction.STATUS_InProgress;
	} // prepareIt

	/**
	 * Approve Document
	 * 
	 * @return true if success
	 */
	public boolean approveIt() {
		log.info("approveIt - " + toString());
		// setIsApproved(true);
		return true;
	} // approveIt

	/**
	 * Reject Approval
	 * 
	 * @return true if success
	 */
	public boolean rejectIt() {
		log.info("rejectIt - " + toString());
		// setIsApproved(false);
		return true;
	} // rejectIt

	/**
	 * Complete Document
	 * 
	 * @return new status (Complete, In Progress, Invalid, Waiting ..)
	 */
	BigDecimal halfAmt = new BigDecimal(.5);

	public String completeIt() {
		// Re-Check
		if (!m_justPrepared) {
			String status = prepareIt();
			if (!DocAction.STATUS_InProgress.equals(status))
				return status;
		}

		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		log.info(toString());

		// User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null) {
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		// Set the definite document number after completed (if needed)
		setDefiniteDocumentNo();

		//
		setProcessed(true);
		// setDocStatus(STATUS_Completed);
		setDocAction(ACTION_Close);

		try {

			X_T_LeaveApplication lv = new X_T_LeaveApplication(Env.getCtx(), get_ID(), get_TrxName());
			BigDecimal leaveDays = new BigDecimal(lv.getT_Leave_Day().toString());

			// ================by ayesha
			BigDecimal fromhalfday = Env.ZERO;
			BigDecimal tohalfday = Env.ZERO;
			if (lv.getFromdate_halfDay().compareTo(Env.ZERO) == 1)
				fromhalfday = (BigDecimal) lv.getFromdate_halfDay();
			if (lv.getTodate_halfDay().compareTo(Env.ZERO) == 1)
				tohalfday = (BigDecimal) lv.getTodate_halfDay();
			if (fromhalfday.compareTo(Env.ZERO) == 1 && tohalfday.compareTo(Env.ZERO) == 1) {
				if (fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 0) {
					m_processMsg = m_processMsg+"Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
				if (fromhalfday.compareTo(Env.ONE) == 0 && tohalfday.compareTo(Env.ONE) == 1) {
					m_processMsg = m_processMsg+"Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
				if (fromhalfday.compareTo(Env.ONE) == 1 && tohalfday.compareTo(Env.ONE) == 1) {
					m_processMsg = m_processMsg+"Invalid Combination of half day.";
					return DocAction.STATUS_Invalid;
				}
			}
			// end

			// tour entry for out station leave
			String leave_Type = getLeave_Type();
			if (leave_Type.equals("OSL")) {
				boolean isokay = createTourEntry();
				if(!isokay) {
					m_processMsg = m_processMsg+"Out Station leave not saved.";
					return DocAction.STATUS_Invalid;
				}

			} else {
				if (fromhalfday.compareTo(Env.ONE) == 1 && tohalfday.compareTo(Env.ZERO) == 1) {

					// =============from half day
					Timestamp startDate = (Timestamp) (lv.getLeaving_From());
					leaveDays = halfAmt;
					//
					boolean isokay = createHistoryAndprocess(startDate, leaveDays, fromhalfday + "");

					// end
					if (isokay) {
						// ================middle leave
						startDate = (Timestamp) (lv.getLeaving_From());
						Timestamp lstartDate = new Timestamp(startDate.getTime() + (1 * 60 * 60 * 24 * 1000));
						Timestamp endDate = (Timestamp) (lv.getLeaving_To());
						Timestamp lenddate = new Timestamp(endDate.getTime() - (1 * 60 * 60 * 24 * 1000));

						Calendar calendarFrom = Calendar.getInstance();
						Calendar calendarTo = Calendar.getInstance();
						calendarFrom.setTimeInMillis(lstartDate.getTime());
						calendarTo.setTimeInMillis(lenddate.getTime());

						long dayFrom = calendarFrom.getTimeInMillis();
						long dayTo = calendarTo.getTimeInMillis();

						long timeInMil = dayTo - dayFrom;

						// long timeInMil = lenddate.getTime() - lstartDate.getTime();
						long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil, TimeUnit.MILLISECONDS));
						BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);

						if (lstartDate.equals(lenddate)) {
							leaveDay = Env.ONE;
						}

						if (leaveDay.compareTo(Env.ZERO) >= 0) {
							leaveDays = leaveDay;
							isokay = createHistoryAndprocess(lstartDate, leaveDays, getPurpose() + "");
							if (!isokay) {
								m_processMsg = "Leave not approved.";
								return DocAction.STATUS_Invalid;
							}
						}
					} else {
						m_processMsg =m_processMsg+ "Leave not approved.";
						return DocAction.STATUS_Invalid;
					}

					// ==============to half day
					startDate = (Timestamp) (lv.getLeaving_To());

					if (isokay) {
						leaveDays = halfAmt;
						isokay = createHistoryAndprocess(startDate, leaveDays, tohalfday + "");
						if (!isokay) {
							m_processMsg = m_processMsg+"Leave not approved.";
							return DocAction.STATUS_Invalid;
						}
					}
					// end
				} else if (fromhalfday.compareTo(Env.ZERO) == 1) {
					// if(fromhalfday.compareTo(new BigDecimal(0.5)) == 0) {

					Timestamp startDate = (Timestamp) (lv.getLeaving_From());
					leaveDays = halfAmt;

					boolean isokay = createHistoryAndprocess(startDate, leaveDays, fromhalfday + "");

					if (isokay) {
						// ==rest part
						startDate = (Timestamp) (lv.getLeaving_From());
						Timestamp lstartDate = new Timestamp(startDate.getTime() + (1 * 60 * 60 * 24 * 1000));
						Timestamp endDate = (Timestamp) (lv.getLeaving_To());

						Calendar calendarFrom = Calendar.getInstance();
						Calendar calendarTo = Calendar.getInstance();
						calendarFrom.setTimeInMillis(lstartDate.getTime());
						calendarTo.setTimeInMillis(endDate.getTime());

						long dayFrom = calendarFrom.getTimeInMillis();
						long dayTo = calendarTo.getTimeInMillis();

						long timeInMil = dayTo - dayFrom;

						// long timeInMil = endDate.getTime() - lstartDate.getTime();
						long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil, TimeUnit.MILLISECONDS));
						BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);

						if (lstartDate.equals(endDate)) {
							leaveDay = Env.ONE;
						}

						if (leaveDay.compareTo(Env.ZERO) == 1) {
							leaveDays = leaveDay;
							isokay = createHistoryAndprocess(lstartDate, leaveDays, getPurpose() + "");
							if (!isokay) {
								m_processMsg =m_processMsg+ "Leave not approved.";
								return DocAction.STATUS_Invalid;
							}
						}
					} else {
						m_processMsg =m_processMsg+ "Leave not approved.";
						return DocAction.STATUS_Invalid;

					}

				} else if (tohalfday.compareTo(Env.ZERO) == 1) {
					// if(tohalfday.compareTo(new BigDecimal(0.5)) == 0) {

					// rest part
					Timestamp startDate = (Timestamp) (lv.getLeaving_From());
					Timestamp endDate = (Timestamp) (lv.getLeaving_To());
					Timestamp lenddate = new Timestamp(endDate.getTime() - (1 * 60 * 60 * 24 * 1000));

					Calendar calendarFrom = Calendar.getInstance();
					Calendar calendarTo = Calendar.getInstance();
					calendarFrom.setTimeInMillis(startDate.getTime());
					calendarTo.setTimeInMillis(lenddate.getTime());

					long dayFrom = calendarFrom.getTimeInMillis();
					long dayTo = calendarTo.getTimeInMillis();

					long timeInMil = dayTo - dayFrom;

					// long timeInMil = lenddate.getTime() - startDate.getTime();
					long totalDayInMil = (TimeUnit.DAYS.convert(timeInMil, TimeUnit.MILLISECONDS));
					BigDecimal leaveDay = BigDecimal.valueOf(totalDayInMil);

					if (startDate.equals(lenddate)) {
						leaveDay = Env.ONE;
					}
					boolean isokay = true;
					if (leaveDay.compareTo(Env.ZERO) == 1) {
						leaveDays = leaveDay;
						isokay = createHistoryAndprocess(startDate, leaveDays, getPurpose() + "");
						if (!isokay) {
							m_processMsg = m_processMsg+"Leave not approved.";
							return DocAction.STATUS_Invalid;
						}
					}

					if (isokay) {
						// =============== last half
						startDate = (Timestamp) (lv.getLeaving_To());
						leaveDays = halfAmt;

						isokay = createHistoryAndprocess(startDate, leaveDays, tohalfday + "");
						if (!isokay) {
							m_processMsg = m_processMsg+"Leave not approved.";
							return DocAction.STATUS_Invalid;
						}
					}

				} else {
					boolean isokay = createHistoryAndprocess(lv.getLeaving_From(), leaveDays, getPurpose() + "");
					if (!isokay) {
						m_processMsg = m_processMsg+"Leave not approved.";
						return DocAction.STATUS_Invalid;
					}

				}
			}
		} catch (Exception e) {
		}

		return DocAction.STATUS_Completed;
	} // completeIt

	private boolean createHistoryAndprocess(Timestamp ServiceDate, BigDecimal leaveDays, String Description) {
		boolean isSaved = true;

		try {
		X_HR_History history = new X_HR_History(Env.getCtx(), 0, get_TrxName());
		history.setAD_Org_ID(getAD_Org_ID());
		history.setHR_Employee_ID(getHR_Employee_ID());
		history.setServiceDate(ServiceDate);
		history.setLeaveTaken(leaveDays);// (durationValue);
		String leave_Type = getLeave_Type();		
		// ==========end
		history.setLeaveType(leave_Type);
		history.setHR_LeaveType_ID(getHR_LeaveType_ID());
		history.setValue(getValue());
		history.setType("V");
		history.setProcessed(false);
		history.setProcessing(false);
		history.setDescription(Description + "");
		history.set_ValueOfColumn("T_LeaveApplication_ID", get_ID());
		boolean rst = history.save();
		if (rst) {
			int recordId = history.get_ID();
			HRHistoryProcessing processing = new HRHistoryProcessing();
			try {
				processing.leaveAppDoIt(Env.getCtx(), recordId, get_TrxName());
			} catch (Exception e) {
				isSaved = false;
				e.printStackTrace();
			}
		} else {
			isSaved = false;
		}
		
		//short leave extra leave (<=4.5 then casual else annual)
		if(isSaved && getLeave_Type().equals("SLV")) {
			
		}
		}catch (Exception e) {
			isSaved = false;
			m_processMsg = m_processMsg+e.getMessage();
		}
		
		return isSaved;
	}

	/**
	 * Set the definite document number after completed
	 */
	private void setDefiniteDocumentNo() {
		MDocType dt = MDocType.get(getCtx(), getC_DocType_ID());

		if (dt.isOverwriteSeqOnComplete()) {
			String value = DB.getDocumentNo(getC_DocType_ID(), get_TrxName(), true, this);
			if (value != null)
				setDocumentNo(value);
		}
	}

	/**
	 * Void Document. Same as Close.
	 * 
	 * @return true if success
	 */
	public boolean voidIt() {
		log.info("voidIt - " + toString());
		// Before Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_VOID);
		if (m_processMsg != null)
			return false;

		if (!closeIt())
			return false;

		// After Void
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_VOID);
		if (m_processMsg != null)
			return false;

		return true;
	} // voidIt

	/**
	 * Close Document. Cancel not delivered Qunatities
	 * 
	 * @return true if success
	 */
	public boolean closeIt() {
		log.info("closeIt - " + toString());
		// Before Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_CLOSE);
		if (m_processMsg != null)
			return false;

		// After Close
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_CLOSE);
		if (m_processMsg != null)
			return false;

		return true;
	} // closeIt

	/**
	 * Reverse Correction
	 * 
	 * @return true if success
	 */
	public boolean reverseCorrectIt() {
		log.info("reverseCorrectIt - " + toString());
		// Before reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		// After reverseCorrect
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSECORRECT);
		if (m_processMsg != null)
			return false;

		return false;
	} // reverseCorrectionIt

	/**
	 * Reverse Accrual - none
	 * 
	 * @return true if success
	 */
	public boolean reverseAccrualIt() {
		log.info("reverseAccrualIt - " + toString());
		// Before reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		// After reverseAccrual
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REVERSEACCRUAL);
		if (m_processMsg != null)
			return false;

		return false;
	} // reverseAccrualIt

	/**
	 * Re-activate
	 * 
	 * @return true if success
	 */
	public boolean reActivateIt() {
		log.info("reActivateIt - " + toString());
		// Before reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_REACTIVATE);
		if (m_processMsg != null)
			return false;

		if (!reverseCorrectIt())
			return false;

		// After reActivate
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_REACTIVATE);
		if (m_processMsg != null)
			return false;

		return true;
	} // reActivateIt

	/*************************************************************************
	 * Get Summary
	 *
	 * @return Summary of Document
	 */
	public String getSummary() {
		StringBuffer sb = new StringBuffer();
		sb.append(getDocumentNo());
		// - User
		sb.append(" - ").append(getUserName());
		// - Description

		return sb.toString();
	} // getSummary

	/**
	 * Get Process Message
	 *
	 * @return clear text error message
	 */
	public String getProcessMsg() {
		return m_processMsg;
	} // getProcessMsg

	/**
	 * Get Document Owner
	 *
	 * @return AD_User_ID
	 */
	public int getDoc_User_ID() {
		return getAD_User_ID();
	}

	/**
	 * Get Document Currency
	 *
	 * @return C_Currency_ID
	 */
	public int getC_Currency_ID() {
		return 322;
	}

	/**
	 * Get User Name
	 *
	 * @return user name
	 */
	public String getUserName() {
		return MUser.get(getCtx(), getAD_User_ID()).getName();
	} // getUserName

	/**
	 * Document Status is Complete or Closed
	 *
	 * @return true if CO, CL or RE
	 */
	public boolean isComplete() {
		String ds = getDocStatus();
		return DOCSTATUS_Completed.equals(ds) || DOCSTATUS_Closed.equals(ds) || DOCSTATUS_Reversed.equals(ds);
	} // isComplete

	@Override
	public BigDecimal getApprovalAmt() {
		// TODO Auto-generated method stub
		return null;
	}

	//
	boolean IsCommit = true;
	private boolean createTourEntry() throws Exception {
		IsCommit = true;
		long oneDayMilSec = 86400000;
		Timestamp minentry = getLeaving_From();
		Timestamp maxentry = getLeaving_To();
		long startDateMilSec = minentry.getTime();
		long endDateMilSec = maxentry.getTime();
		String smaxentryWithTime = null;
		//String timePart = "00.00.00.0";
		PreparedStatement stmt = null;
		ResultSet rset = null;
		String Des = null;
		X_HR_Employee emp = new X_HR_Employee(Env.getCtx(), getHR_Employee_ID(), get_TrxName());
		String EmpValue = emp.getValue();
		BigDecimal point = Env.ZERO;
		
		for (long d = startDateMilSec; d <= endDateMilSec; d = d+ oneDayMilSec) {
			System.out.println(new Date(startDateMilSec));
			java.util.Date cdate2 = new Date(d);
			SimpleDateFormat sdf1 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String datestr = sdf1.format(cdate2);
			smaxentryWithTime = datestr.toString();
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			cdate2 = (Date) formatter.parse(datestr);
			String minDt = datestr.toString();

			/* calculate friday and alter saturday */
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(cdate2);
			Integer day_of_wk = calendar.get(Calendar.DAY_OF_WEEK);
			Integer week_of_mnt = calendar.get(Calendar.DAY_OF_WEEK_IN_MONTH);

			PreparedStatement pstmt2 = null;
			// holiday/////////////////////////////
			StringBuffer sql = new StringBuffer("");
			sql.append(" select name as hday,date1,to_char(date1, 'day') as day"
					+ " from c_nonbusinessday"
					+ " where (trunc(date1) between '"
					+ datestr
					+ "' and '" + datestr + "')");

			System.out.println("Holiday Count:" + sql);
			try {
				rset = null;
				pstmt2 = DB.prepareStatement(sql.toString(),
						get_TrxName());
				rset = pstmt2.executeQuery();
				if (rset.next()) {
					long timeDifference = maxentry.getHours()
							- minentry.getHours();
					Des = String.valueOf(timeDifference);
				} else {
					if ((day_of_wk == 6)
							|| ((day_of_wk == 7 && week_of_mnt != 1) && (day_of_wk == 7 && week_of_mnt != 3))) {
						Des = "8";
					} else {
						Des = "Tour";
					}
				}

				rset.close();
				pstmt2.close();
			} catch (SQLException e1) {

				log.log(Level.SEVERE, "", e1);
				rset.close();
				pstmt2.close();
				IsCommit = false;
			}

			String date2 = datestr.concat("");

			String sqld = null;

			sqld = "Select HR_HOSwSummery_id from HR_HOSwSummery where work_no= '"
					+ EmpValue
					+ "'"
					+ "  and trunc(minentry) = '"
					+ datestr + "'" +
					"  and late like '%Tour%'";

			stmt = null;
			int HR_HOSwSummery_id = 0;
			try {
				rset = null;
				stmt = null;
				boolean rsDelete = true;
				stmt = DB.prepareStatement(sqld, get_TrxName());
				rset = stmt.executeQuery();
				if (rset.next()) {
					HR_HOSwSummery_id = rset.getInt(1);
				}
				rset.close();
				stmt.close();
				if (HR_HOSwSummery_id > 0) {
												
					String sqldsummery = null;
					int del=-1;
					sqldsummery = "delete from HR_HOSwSummery where HR_HOSwSummery_id= " + HR_HOSwSummery_id;

					PreparedStatement stmt1 = null;
					try {
						stmt1 = DB.prepareStatement(sqldsummery, get_TrxName());
						del = stmt1.executeUpdate();
						stmt1.close();
						stmt1 = null;
					} catch (SQLException e1) {
						log.log(Level.SEVERE, "", e1);
					}
					if (del <= 0) {
						rsDelete=false;
					}																	
				}
				if (rsDelete && IsCommit) {										
					
					Timestamp minDt_t =  Timestamp.valueOf(minDt);
					Timestamp smaxentryWithTime_t =  Timestamp.valueOf(smaxentryWithTime);

					X_HR_HOSwSummery hosw = new X_HR_HOSwSummery(Env.getCtx(),0,get_TrxName());
				    hosw.setWork_No(EmpValue);
				    hosw.setMinEntry(minDt_t);
				  	hosw.setMaxEntry(smaxentryWithTime_t);
				    hosw.setLate(Des);
				    hosw.setPoint(point);
				    hosw.setRemarks(getPurpose());
				    if(!hosw.save()) {
				    	IsCommit=false; 
				    }
																				
					if (IsCommit) {
						Update_HRAttenndance(EmpValue, minentry);
						IsCommit = true;
					} else {
						IsCommit = false;
						m_processMsg = "Attendance is not Created";						
					}

				} else {
					IsCommit = false;
					m_processMsg = " Could not save Attendance information.";
				}
			} catch (Exception e) {
				try {
					IsCommit = false;
					m_processMsg = "Transaction Rolled Back.Could not save.";					
					if (rset != null) {
						rset.close();
					}
					if (stmt != null) {
						stmt.close();
					}
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep"+ e1.getMessage());
					IsCommit = false;
				}
				System.out.println("trx Rollback Excep"+ e.getMessage());
			}
		}
	
		return IsCommit;
	}

	private boolean Update_HRAttenndance(String work_no, Timestamp minentry) throws SQLException {
		StringBuffer sql = new StringBuffer("");
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		Integer HR_Period_ID = 0;
		Timestamp startdate = null;
		Timestamp enddate = null;
		Integer HR_Employee_ID = 0;
		Integer AD_Org_ID = 0;
		BigDecimal present = Env.ZERO;
		boolean active = true;
		int HR_Attendance_ID = 0;
		BigDecimal fday = Env.ZERO;
		BigDecimal sday = Env.ZERO;
		BigDecimal esday = Env.ZERO;
		BigDecimal count = Env.ZERO;
		Date fdate;
		Date sdate;
		BigDecimal halfday = new BigDecimal(.5);
		BigDecimal plv = Env.ZERO;
		BigDecimal hday = Env.ZERO;
		BigDecimal hdayp = Env.ZERO;
		int HR_Job_ID = 0;
		int HR_Department_ID = 0;
		Timestamp EStartDate = null;

		sql = new StringBuffer("");
		sql.append("Select HR_Employee_ID,AD_Org_ID,HR_Job_ID,HR_Department_ID,StartDate from hr_employee where value ='"
				+ work_no + "'");
		System.out.println(sql);
		try {
			pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
			rs = pstmt.executeQuery();
			if (rs.next()) {
				HR_Employee_ID = rs.getInt(1);
				AD_Org_ID = rs.getInt(2);
				HR_Job_ID = rs.getInt(3);
				HR_Department_ID = rs.getInt(4);
				EStartDate = rs.getTimestamp(5);
			}
			rs.close();
			pstmt.close();
			if (HR_Employee_ID > 0) {
				rs = null;
				pstmt = null;
				sql = new StringBuffer("");

				java.sql.Date date = new java.sql.Date(minentry.getTime());
				sql.append("SELECT hr_period_id,startdate,enddate from hr_period where '"
						+ date + "' between startdate  and enddate ");

				System.out.println(sql);
				pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
				rs = pstmt.executeQuery();

				if (rs.next()) {
					HR_Period_ID = rs.getInt(1);
					startdate = rs.getTimestamp(2);
					enddate = rs.getTimestamp(3);
				}
				rs.close();
				pstmt.close();

				if (HR_Period_ID > 0) {
					rs = null;
					pstmt = null;
					String sqld = ("SELECT HR_Attendance_ID FROM HR_Attendance WHERE HR_EMPLOYEE_ID = '"
							+ HR_Employee_ID
							+ "'"
							+ " AND HR_PERIOD_ID = '"
							+ HR_Period_ID + "'");
					pstmt = DB.prepareStatement(sqld.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						HR_Attendance_ID = rs.getInt(1);
						System.out.println("HR_Attendance_ID "
								+ HR_Attendance_ID);

					}
					pstmt.close();
					rs.close();
					// ///////////////////////////////Attendance
					sql = new StringBuffer("");					
					sql.append(" select count(Distinct trunc(minentry)) from HR_HOSwSummery"
							+ " where   trunc(minentry) "
							+ " between '"
							+ startdate
							+ "'  and '"
							+ enddate
							+ "'"
							+ " and work_no = '"
							+ work_no
							+ "'"
							+ " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						present = rs.getBigDecimal(1);
						System.out.println("present" + present);

					}
					rs.close();
					pstmt.close();
					
					// /////////////////////////For friday//////////////////////
					sql = new StringBuffer("");
					sql.append("(Select count(dname) as wend" + " from "
							+ " (select to_char(((generate_series('"
							+ startdate + "', '" + enddate
							+ "', '1 day'::interval))::date), 'day') as dname"
							+ " ,((generate_series('" + startdate + "', '"
							+ enddate + "', '1 day'::interval))::date) as dayn"
							+ " )as a" + " where a.dname= 'friday   ')");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();

					if (rs.next()) {
						fday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();
					sql = new StringBuffer("");
					sql.append(" select hr_employee_id,sum(h) as fridaylieu"
							+ " from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"
							+ " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"
							+ " from  hr_hoswsummery as hrs"
							+ " left join hr_employee as hre on (hrs.work_no = hre.value)"
							+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
							+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
							+ " where (hre.hr_employee_id = '"
							+ HR_Employee_ID
							+ "') and"
							+ " (trunc(minentry) between '"
							+ startdate
							+ "'  and '"
							+ enddate
							+ "')"
							+ " and late != 'Yes' and late != 'No'and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%' and late not like '%Tour%'"
							+ " and to_char(minentry,'day') like '%friday%')as f)as f1"
							+ " group by hr_employee_id"
							+ " order by hr_employee_id");
					System.out.println("Query: " + sql);
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						count = rs.getBigDecimal(2);
						System.out.println("Friday lieu" + count);
					}
					if (rs != null)
						rs.close();
					pstmt.close();
					fday = fday.subtract(count);

					// friday//////////////////////////////
					// //////////////////////half day
					// present////////////////////////
					sql = new StringBuffer("");
					sql.append(" select sum(COALESCE(plv,0)) as plv,hr_employee_id"
							+ " from ( select (cast(count(minentry)as float)/4 ) as plv,hr_employee_id"
							+ " from ( select work_no,hr_employee_id,late,trunc(minentry) as minentry"
							+ " from hr_hoswsummery as hrs"
							+ " join hr_employee as hre on (hrs.work_no = hre.value)"
							+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
							+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
							+ " where (hre.hr_employee_id = '"
							+ HR_Employee_ID
							+ "') "
							+ " and (late  like '%LV%' or  late like '%MAL%' or  late like '%OL%' or late like '%Yes%' or late like '%No%')"
							+ " and (trunc(minentry) between '"
							+ startdate
							+ "' and '"
							+ enddate
							+ "')"
							+ " order by work_no,minentry)as d"
							+ " group by minentry,hr_employee_id"
							+ " having count(minentry) > 1) as d1"
							+ " group by hr_employee_id");

					rs = null;
					pstmt = null;

					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						plv = rs.getBigDecimal(1);
						System.out.println();
					}
					if (rs != null)
						rs.close();
					pstmt.close();
					if (plv != null && plv.compareTo(Env.ZERO) == 1)
						present = present.subtract(plv);

					// //////////////////////////end//////////////////////////////////////
					sql = new StringBuffer("");
					sql.append("(Select count(dname) as wend" + " from "
							+ " (select to_char(((generate_series('"
							+ startdate + "', '" + enddate
							+ "', '1 day'::interval))::date), 'day') as dname"
							+ " )as a" + " where a.dname like '%saturday%')");

					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();

					if (rs.next()) {
						sday = rs.getBigDecimal(1);
						System.out.println("Saturday " + fday);
					}
					if (rs != null)
						rs.close();
					pstmt.close();

					sql = new StringBuffer("");
					sql.append("select count(day)"
							+ " from( select to_char(minentry, 'day') as day"
							+ " from HR_HOSwSummery "
							+ " where trunc(minentry) between '"
							+ startdate
							+ "' and '"
							+ enddate
							+ "' "
							+ " and  work_no = '"
							+ work_no
							+ "'"
							+ " and late not like '%LV%' and  late not like '%MAL%' and  late not like '%OL%'"
							+ " and to_char(minentry, 'day') like '%saturday%')as t");
					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						esday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();

					// ///////////////////////////Holiday
					// Count///////////////////

					sql = new StringBuffer("");
					sql.append(" select count(day) as hday from"
							+ " (select 1 as a,name as hday,date1,to_char(date1, 'day') as day"
							+ " from c_nonbusinessday"
							+ " where (trunc(date1) between '" + startdate
							+ "'  and '" + enddate + "')"
							+ " )as h where h.day not like '%friday%'"
							+ " group by h.a");

					rs = null;
					pstmt = null;
					pstmt = DB.prepareStatement(sql.toString(), get_TrxName());
					rs = pstmt.executeQuery();
					if (rs.next()) {
						hday = rs.getBigDecimal(1);
					}
					if (rs != null)
						rs.close();
					pstmt.close();

					if (hday != Env.ZERO) {
						// //////////////////////hday
						// present////////////////////////////
						sql = new StringBuffer("");
						sql.append(" select hr_employee_id,sum(h) as hdaylieu"
								+ " from ( select 1 as a,hr_employee_id,case when cast(late as int) >= 6 then 1 else .5 end as h"
								+ " from ( select late as late,hr_employee_id,to_char(minentry,'day'),minentry"
								+ " from  hr_hoswsummery as hrs"
								+ " left join hr_employee as hre on (hrs.work_no = hre.value)"
								+ " join hr_department as hrd on (hrd.hr_department_id = hre.hr_department_id)"
								+ " join hr_job as hrj on (hre.hr_job_id = hrj.hr_job_id)"
								+ " where (hre.hr_employee_id = '"
								+ HR_Employee_ID
								+ "') and"
								+ " (trunc(minentry) between '"
								+ startdate
								+ "'  and '"
								+ enddate
								+ "')"
								+ " and late != 'Yes' and late != 'No' and late not like '%LV%' and  late not like '%MAL%' and late not like '%Tour%' and late not like '%OL%'"
								+ " and to_char(minentry,'day') not like '%friday%')as f)as f1"
								+ " group by hr_employee_id"
								+ " order by hr_employee_id");
						rs = null;
						pstmt = null;
						pstmt = DB.prepareStatement(sql.toString(),
								get_TrxName());
						rs = pstmt.executeQuery();
						if (rs.next()) {
							hdayp = rs.getBigDecimal(2);
						}
						if (rs != null)
							rs.close();
						pstmt.close();
						// //////////////////////end/////////////////////////////////////
					}
					// ///////////////////////////////////////////////////////////

					if (AD_Org_ID != 1000125) // without toon bangla
					{
						sday = sday.divide(new BigDecimal(2));
						esday = esday.divide(new BigDecimal(2));
						present = present.subtract(esday);
					}

					if (HR_Attendance_ID > 0) {
						X_HR_Attendance HRAttendance = new X_HR_Attendance(
								Env.getCtx(), HR_Attendance_ID, get_TrxName());
						System.out.println("object created");
						if (!HRAttendance.isProcessed()) // priyanka,May 8
						{
							HRAttendance.setPresent(present);
							HRAttendance.setWeeklyHoliday(fday.add(sday));
							HRAttendance.setFestivalHoliday(hday
									.subtract(hdayp));
							Boolean is_Save = HRAttendance.save();
							if (is_Save == false) {
								IsCommit = false;
								m_processMsg = "Data Not Updated in HR_Attendance For employee" + rs.getInt(1);
							}
						}

					} else {
						System.out
								.println("----------Attendance Processing----------");
						X_HR_Attendance HRAttendance = new X_HR_Attendance(
								Env.getCtx(), 0, get_TrxName());

						HRAttendance.setAD_Org_ID(AD_Org_ID);
						HRAttendance.setIsActive(active);
						HRAttendance.setValue(work_no);
						HRAttendance.setHR_Period_ID(HR_Period_ID);
						HRAttendance.setHR_Employee_ID(HR_Employee_ID);
						HRAttendance.setProcessing(false);
						HRAttendance.setPresent(present);
						HRAttendance.setWeeklyHoliday(fday.add(sday));
						HRAttendance.setFestivalHoliday(hday.subtract(hdayp));

						Boolean is_Save = HRAttendance.save();
						if (is_Save == false) {
							IsCommit = false;
							m_processMsg = "Data not inserted in HR_Attendance For employee" + rs.getInt(1);
						}
					}
				} else {
					System.out.println("No Period is mentioned");
				}
			}
		} catch (SQLException e) {
			log.log(Level.SEVERE, "", e);
		} finally {
			DB.close(pstmt);
			if (rs != null)
				rs.close();
			if (pstmt != null)
				pstmt.close();			
		}
		
		return IsCommit;
	}

} // MBillChecking
