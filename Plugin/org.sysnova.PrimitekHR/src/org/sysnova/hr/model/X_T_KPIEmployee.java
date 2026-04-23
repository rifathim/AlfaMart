/******************************************************************************
 * Product: iDempiere ERP & CRM Smart Business Solution                       *
 * Copyright (C) 1999-2012 ComPiere, Inc. All Rights Reserved.                *
 * This program is free software, you can redistribute it and/or modify it    *
 * under the terms version 2 of the GNU General Public License as published   *
 * by the Free Software Foundation. This program is distributed in the hope   *
 * that it will be useful, but WITHOUT ANY WARRANTY, without even the implied *
 * warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.           *
 * See the GNU General Public License for more details.                       *
 * You should have received a copy of the GNU General Public License along    *
 * with this program, if not, write to the Free Software Foundation, Inc.,    *
 * 59 Temple Place, Suite 330, Boston, MA 02111-1307 USA.                     *
 * For the text or an alternative of this public license, you may reach us    *
 * ComPiere, Inc., 2620 Augustine Dr. #245, Santa Clara, CA 95054, USA        *
 * or via info@compiere.org or http://www.compiere.org/license.html           *
 *****************************************************************************/
/** Generated Model - DO NOT CHANGE */
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;
import org.compiere.model.*;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;

/**
 * Generated Model for T_KPIEmployee
 * 
 * @author iDempiere (generated)
 * @version Release 12 - $Id$
 */
@org.adempiere.base.Model(table = "T_KPIEmployee")
public class X_T_KPIEmployee extends PO implements I_T_KPIEmployee, I_Persistent {

	/**
	 *
	 */
	private static final long serialVersionUID = 20250831L;

	/** Standard Constructor */
	public X_T_KPIEmployee(Properties ctx, int T_KPIEmployee_ID, String trxName) {
		super(ctx, T_KPIEmployee_ID, trxName);
		/**
		 * if (T_KPIEmployee_ID == 0) { setIsDistribute (false); // N
		 * setIsDistributeReviewer (false); // N setProcessed (false); // N
		 * setT_KPIEmployee_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIEmployee(Properties ctx, int T_KPIEmployee_ID, String trxName, String... virtualColumns) {
		super(ctx, T_KPIEmployee_ID, trxName, virtualColumns);
		/**
		 * if (T_KPIEmployee_ID == 0) { setIsDistribute (false); // N
		 * setIsDistributeReviewer (false); // N setProcessed (false); // N
		 * setT_KPIEmployee_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIEmployee(Properties ctx, String T_KPIEmployee_UU, String trxName) {
		super(ctx, T_KPIEmployee_UU, trxName);
		/**
		 * if (T_KPIEmployee_UU == null) { setIsDistribute (false); // N
		 * setIsDistributeReviewer (false); // N setProcessed (false); // N
		 * setT_KPIEmployee_ID (0); setValue (null); }
		 */
	}

	/** Standard Constructor */
	public X_T_KPIEmployee(Properties ctx, String T_KPIEmployee_UU, String trxName, String... virtualColumns) {
		super(ctx, T_KPIEmployee_UU, trxName, virtualColumns);
		/**
		 * if (T_KPIEmployee_UU == null) { setIsDistribute (false); // N
		 * setIsDistributeReviewer (false); // N setProcessed (false); // N
		 * setT_KPIEmployee_ID (0); setValue (null); }
		 */
	}

	/** Load Constructor */
	public X_T_KPIEmployee(Properties ctx, ResultSet rs, String trxName) {
		super(ctx, rs, trxName);
	}

	/**
	 * AccessLevel
	 * 
	 * @return 3 - Client - Org
	 */
	protected int get_AccessLevel() {
		return accessLevel.intValue();
	}

	/** Load Meta Data */
	protected POInfo initPO(Properties ctx) {
		POInfo poi = POInfo.getPOInfo(ctx, Table_ID, get_TrxName());
		return poi;
	}

	public String toString() {
		StringBuilder sb = new StringBuilder("X_T_KPIEmployee[").append(get_ID()).append(",Name=").append(getName())
				.append("]");
		return sb.toString();
	}

	/**
	 * Set AppraiseeComment.
	 * 
	 * @param AppraiseeComment AppraiseeComment
	 */
	public void setAppraiseeComment(String AppraiseeComment) {
		set_Value(COLUMNNAME_AppraiseeComment, AppraiseeComment);
	}

	/**
	 * Get AppraiseeComment.
	 * 
	 * @return AppraiseeComment
	 */
	public String getAppraiseeComment() {
		return (String) get_Value(COLUMNNAME_AppraiseeComment);
	}

	/**
	 * Set AppraiseeTraining.
	 * 
	 * @param AppraiseeTraining AppraiseeTraining
	 */
	public void setAppraiseeTraining(String AppraiseeTraining) {
		set_Value(COLUMNNAME_AppraiseeTraining, AppraiseeTraining);
	}

	/**
	 * Get AppraiseeTraining.
	 * 
	 * @return AppraiseeTraining
	 */
	public String getAppraiseeTraining() {
		return (String) get_Value(COLUMNNAME_AppraiseeTraining);
	}

	/**
	 * Set AppraiserComment.
	 * 
	 * @param AppraiserComment AppraiserComment
	 */
	public void setAppraiserComment(String AppraiserComment) {
		set_Value(COLUMNNAME_AppraiserComment, AppraiserComment);
	}

	/**
	 * Get AppraiserComment.
	 * 
	 * @return AppraiserComment
	 */
	public String getAppraiserComment() {
		return (String) get_Value(COLUMNNAME_AppraiserComment);
	}

	/**
	 * Set AppraiserProposal.
	 * 
	 * @param AppraiserProposal AppraiserProposal
	 */
	public void setAppraiserProposal(String AppraiserProposal) {
		set_Value(COLUMNNAME_AppraiserProposal, AppraiserProposal);
	}

	/**
	 * Get AppraiserProposal.
	 * 
	 * @return AppraiserProposal
	 */
	public String getAppraiserProposal() {
		return (String) get_Value(COLUMNNAME_AppraiserProposal);
	}

	/**
	 * Set ApraiserComments.
	 * 
	 * @param ApraiserComments ApraiserComments
	 */
	public void setApraiserComments(String ApraiserComments) {
		set_Value(COLUMNNAME_ApraiserComments, ApraiserComments);
	}

	/**
	 * Get ApraiserComments.
	 * 
	 * @return ApraiserComments
	 */
	public String getApraiserComments() {
		return (String) get_Value(COLUMNNAME_ApraiserComments);
	}

	/**
	 * Set Date From.
	 * 
	 * @param DateFrom Starting date for a range
	 */
	public void setDateFrom(Timestamp DateFrom) {
		set_Value(COLUMNNAME_DateFrom, DateFrom);
	}

	/**
	 * Get Date From.
	 * 
	 * @return Starting date for a range
	 */
	public Timestamp getDateFrom() {
		return (Timestamp) get_Value(COLUMNNAME_DateFrom);
	}

	/**
	 * Set Date To.
	 * 
	 * @param DateTo End date of a date range
	 */
	public void setDateTo(Timestamp DateTo) {
		set_Value(COLUMNNAME_DateTo, DateTo);
	}

	/**
	 * Get Date To.
	 * 
	 * @return End date of a date range
	 */
	public Timestamp getDateTo() {
		return (Timestamp) get_Value(COLUMNNAME_DateTo);
	}

	/**
	 * Set Description.
	 * 
	 * @param Description Optional short description of the record
	 */
	public void setDescription(String Description) {
		set_Value(COLUMNNAME_Description, Description);
	}

	/**
	 * Get Description.
	 * 
	 * @return Optional short description of the record
	 */
	public String getDescription() {
		return (String) get_Value(COLUMNNAME_Description);
	}

	public org.eevolution.model.I_HR_Department getHR_Department() throws RuntimeException {
		return (org.eevolution.model.I_HR_Department) MTable
				.get(getCtx(), org.eevolution.model.I_HR_Department.Table_ID)
				.getPO(getHR_Department_ID(), get_TrxName());
	}

	/**
	 * Set Payroll Department.
	 * 
	 * @param HR_Department_ID Payroll Department
	 */
	public void setHR_Department_ID(int HR_Department_ID) {
		if (HR_Department_ID < 1)
			set_Value(COLUMNNAME_HR_Department_ID, null);
		else
			set_Value(COLUMNNAME_HR_Department_ID, Integer.valueOf(HR_Department_ID));
	}

	/**
	 * Get Payroll Department.
	 * 
	 * @return Payroll Department
	 */
	public int getHR_Department_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Department_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_EmployeeApraiser() throws RuntimeException {
		return (org.eevolution.model.I_HR_Employee) MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
				.getPO(getHR_EmployeeApraiser_ID(), get_TrxName());
	}

	/**
	 * Set HR_EmployeeApraiser_ID.
	 * 
	 * @param HR_EmployeeApraiser_ID HR_EmployeeApraiser_ID
	 */
	public void setHR_EmployeeApraiser_ID(int HR_EmployeeApraiser_ID) {
		if (HR_EmployeeApraiser_ID < 1)
			set_Value(COLUMNNAME_HR_EmployeeApraiser_ID, null);
		else
			set_Value(COLUMNNAME_HR_EmployeeApraiser_ID, Integer.valueOf(HR_EmployeeApraiser_ID));
	}

	/**
	 * Get HR_EmployeeApraiser_ID.
	 * 
	 * @return HR_EmployeeApraiser_ID
	 */
	public int getHR_EmployeeApraiser_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_EmployeeApraiser_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_EmployeeReviewer() throws RuntimeException {
		return (org.eevolution.model.I_HR_Employee) MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
				.getPO(getHR_EmployeeReviewer_ID(), get_TrxName());
	}

	/**
	 * Set HR_EmployeeReviewer_ID.
	 * 
	 * @param HR_EmployeeReviewer_ID HR_EmployeeReviewer_ID
	 */
	public void setHR_EmployeeReviewer_ID(int HR_EmployeeReviewer_ID) {
		if (HR_EmployeeReviewer_ID < 1)
			set_Value(COLUMNNAME_HR_EmployeeReviewer_ID, null);
		else
			set_Value(COLUMNNAME_HR_EmployeeReviewer_ID, Integer.valueOf(HR_EmployeeReviewer_ID));
	}

	/**
	 * Get HR_EmployeeReviewer_ID.
	 * 
	 * @return HR_EmployeeReviewer_ID
	 */
	public int getHR_EmployeeReviewer_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_EmployeeReviewer_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException {
		return (org.eevolution.model.I_HR_Employee) MTable.get(getCtx(), org.eevolution.model.I_HR_Employee.Table_ID)
				.getPO(getHR_Employee_ID(), get_TrxName());
	}

	/**
	 * Set Payroll Employee.
	 * 
	 * @param HR_Employee_ID Payroll Employee
	 */
	public void setHR_Employee_ID(int HR_Employee_ID) {
		if (HR_Employee_ID < 1)
			set_Value(COLUMNNAME_HR_Employee_ID, null);
		else
			set_Value(COLUMNNAME_HR_Employee_ID, Integer.valueOf(HR_Employee_ID));
	}

	/**
	 * Get Payroll Employee.
	 * 
	 * @return Payroll Employee
	 */
	public int getHR_Employee_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Employee_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	public org.eevolution.model.I_HR_Job getHR_Job() throws RuntimeException {
		return (org.eevolution.model.I_HR_Job) MTable.get(getCtx(), org.eevolution.model.I_HR_Job.Table_ID)
				.getPO(getHR_Job_ID(), get_TrxName());
	}

	/**
	 * Set Payroll Job.
	 * 
	 * @param HR_Job_ID Payroll Job
	 */
	public void setHR_Job_ID(int HR_Job_ID) {
		if (HR_Job_ID < 1)
			set_Value(COLUMNNAME_HR_Job_ID, null);
		else
			set_Value(COLUMNNAME_HR_Job_ID, Integer.valueOf(HR_Job_ID));
	}

	/**
	 * Get Payroll Job.
	 * 
	 * @return Payroll Job
	 */
	public int getHR_Job_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_HR_Job_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set Comment/Help.
	 * 
	 * @param Help Comment or Hint
	 */
	public void setHelp(String Help) {
		set_Value(COLUMNNAME_Help, Help);
	}

	/**
	 * Get Comment/Help.
	 * 
	 * @return Comment or Hint
	 */
	public String getHelp() {
		return (String) get_Value(COLUMNNAME_Help);
	}

	/**
	 * Set IncrementAmount.
	 * 
	 * @param IncrementAmount IncrementAmount
	 */
	public void setIncrementAmount(BigDecimal IncrementAmount) {
		set_Value(COLUMNNAME_IncrementAmount, IncrementAmount);
	}

	/**
	 * Get IncrementAmount.
	 * 
	 * @return IncrementAmount
	 */
	public BigDecimal getIncrementAmount() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_IncrementAmount);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/** Agree = Agree */
	public static final String ISAGREE_Agree = "Agree";
	/** DisAgree = DisAgree */
	public static final String ISAGREE_DisAgree = "DisAgree";

	/**
	 * Set IsAgree.
	 * 
	 * @param IsAgree IsAgree
	 */
	public void setIsAgree(String IsAgree) {

		set_Value(COLUMNNAME_IsAgree, IsAgree);
	}

	/**
	 * Get IsAgree.
	 * 
	 * @return IsAgree
	 */
	public String getIsAgree() {
		return (String) get_Value(COLUMNNAME_IsAgree);
	}

	/**
	 * Set IsAgree_1.
	 * 
	 * @param IsAgree_1 IsAgree_1
	 */
	public void setIsAgree_1(String IsAgree_1) {
		set_Value(COLUMNNAME_IsAgree_1, IsAgree_1);
	}

	/**
	 * Get IsAgree_1.
	 * 
	 * @return IsAgree_1
	 */
	public String getIsAgree_1() {
		return (String) get_Value(COLUMNNAME_IsAgree_1);
	}

	/**
	 * Set IsDistribute.
	 * 
	 * @param IsDistribute IsDistribute
	 */
	public void setIsDistribute(boolean IsDistribute) {
		set_Value(COLUMNNAME_IsDistribute, Boolean.valueOf(IsDistribute));
	}

	/**
	 * Get IsDistribute.
	 * 
	 * @return IsDistribute
	 */
	public boolean isDistribute() {
		Object oo = get_Value(COLUMNNAME_IsDistribute);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set IsDistributeReviewer.
	 * 
	 * @param IsDistributeReviewer IsDistributeReviewer
	 */
	public void setIsDistributeReviewer(boolean IsDistributeReviewer) {
		set_Value(COLUMNNAME_IsDistributeReviewer, Boolean.valueOf(IsDistributeReviewer));
	}

	/**
	 * Get IsDistributeReviewer.
	 * 
	 * @return IsDistributeReviewer
	 */
	public boolean isDistributeReviewer() {
		Object oo = get_Value(COLUMNNAME_IsDistributeReviewer);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Name.
	 * 
	 * @param Name Alphanumeric identifier of the entity
	 */
	public void setName(String Name) {
		set_Value(COLUMNNAME_Name, Name);
	}

	/**
	 * Get Name.
	 * 
	 * @return Alphanumeric identifier of the entity
	 */
	public String getName() {
		return (String) get_Value(COLUMNNAME_Name);
	}

	/**
	 * Get Record ID/ColumnName
	 * 
	 * @return ID/ColumnName pair
	 */
	public KeyNamePair getKeyNamePair() {
		return new KeyNamePair(get_ID(), getName());
	}

	/**
	 * Set Position.
	 * 
	 * @param Position Position
	 */
	public void setPosition(String Position) {
		set_Value(COLUMNNAME_Position, Position);
	}

	/**
	 * Get Position.
	 * 
	 * @return Position
	 */
	public String getPosition() {
		return (String) get_Value(COLUMNNAME_Position);
	}

	/**
	 * Set Processed.
	 * 
	 * @param Processed The document has been processed
	 */
	public void setProcessed(boolean Processed) {
		set_Value(COLUMNNAME_Processed, Boolean.valueOf(Processed));
	}

	/**
	 * Get Processed.
	 * 
	 * @return The document has been processed
	 */
	public boolean isProcessed() {
		Object oo = get_Value(COLUMNNAME_Processed);
		if (oo != null) {
			if (oo instanceof Boolean)
				return ((Boolean) oo).booleanValue();
			return "Y".equals(oo);
		}
		return false;
	}

	/**
	 * Set Score.
	 * 
	 * @param Score Score
	 */
	public void setScore(BigDecimal Score) {
		set_Value(COLUMNNAME_Score, Score);
	}

	/**
	 * Get Score.
	 * 
	 * @return Score
	 */
	public BigDecimal getScore() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Score);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Score_1.
	 * 
	 * @param Score_1 Score_1
	 */
	public void setScore_1(BigDecimal Score_1) {
		set_Value(COLUMNNAME_Score_1, Score_1);
	}

	/**
	 * Get Score_1.
	 * 
	 * @return Score_1
	 */
	public BigDecimal getScore_1() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_Score_1);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set Start Date.
	 * 
	 * @param StartDate First effective day (inclusive)
	 */
	public void setStartDate(Timestamp StartDate) {
		set_Value(COLUMNNAME_StartDate, StartDate);
	}

	/**
	 * Get Start Date.
	 * 
	 * @return First effective day (inclusive)
	 */
	public Timestamp getStartDate() {
		return (Timestamp) get_Value(COLUMNNAME_StartDate);
	}

	/**
	 * Set Start Point.
	 * 
	 * @param StartPoint Start point of the gradient colors
	 */
	public void setStartPoint(String StartPoint) {
		set_Value(COLUMNNAME_StartPoint, StartPoint);
	}

	/**
	 * Get Start Point.
	 * 
	 * @return Start point of the gradient colors
	 */
	public String getStartPoint() {
		return (String) get_Value(COLUMNNAME_StartPoint);
	}

	/**
	 * Set T_KPIEmployee.
	 * 
	 * @param T_KPIEmployee_ID T_KPIEmployee
	 */
	public void setT_KPIEmployee_ID(int T_KPIEmployee_ID) {
		if (T_KPIEmployee_ID < 1)
			set_ValueNoCheck(COLUMNNAME_T_KPIEmployee_ID, null);
		else
			set_ValueNoCheck(COLUMNNAME_T_KPIEmployee_ID, Integer.valueOf(T_KPIEmployee_ID));
	}

	/**
	 * Get T_KPIEmployee.
	 * 
	 * @return T_KPIEmployee
	 */
	public int getT_KPIEmployee_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_T_KPIEmployee_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/**
	 * Set T_KPIEmployee_UU.
	 * 
	 * @param T_KPIEmployee_UU T_KPIEmployee_UU
	 */
	public void setT_KPIEmployee_UU(String T_KPIEmployee_UU) {
		set_Value(COLUMNNAME_T_KPIEmployee_UU, T_KPIEmployee_UU);
	}

	/**
	 * Get T_KPIEmployee_UU.
	 * 
	 * @return T_KPIEmployee_UU
	 */
	public String getT_KPIEmployee_UU() {
		return (String) get_Value(COLUMNNAME_T_KPIEmployee_UU);
	}

	/**
	 * Set TotalWeight.
	 * 
	 * @param TotalWeight TotalWeight
	 */
	public void setTotalWeight(BigDecimal TotalWeight) {
		set_Value(COLUMNNAME_TotalWeight, TotalWeight);
	}

	/**
	 * Get TotalWeight.
	 * 
	 * @return TotalWeight
	 */
	public BigDecimal getTotalWeight() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TotalWeight);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/** Business &amp; People Leadership Excellence = 1 */
	public static final String TRAININGNO1_BusinessPeopleLeadershipExcellence = "1";
	/** Supply Chain Management &amp; Procurement Strategy = 10 */
	public static final String TRAININGNO1_SupplyChainManagementProcurementStrategy = "10";
	/** Logistics, Inventory &amp; Store Management = 11 */
	public static final String TRAININGNO1_LogisticsInventoryStoreManagement = "11";
	/** Export- Import Management = 12 */
	public static final String TRAININGNO1_Export_ImportManagement = "12";
	/** Financial Management &amp; Analysis = 13 */
	public static final String TRAININGNO1_FinancialManagementAnalysis = "13";
	/** Coaching for Excellence = 14 */
	public static final String TRAININGNO1_CoachingForExcellence = "14";
	/** Effective Performance Management = 15 */
	public static final String TRAININGNO1_EffectivePerformanceManagement = "15";
	/** Increasing Efficiency by using Excel = 16 */
	public static final String TRAININGNO1_IncreasingEfficiencyByUsingExcel = "16";
	/** Project Management = 17 */
	public static final String TRAININGNO1_ProjectManagement = "17";
	/** Finance for Non- Finance Manager = 18 */
	public static final String TRAININGNO1_FinanceForNon_FinanceManager = "18";
	/** VAT &amp; Customs Management = 19 */
	public static final String TRAININGNO1_VATCustomsManagement = "19";
	/** Advance Leadership Skills = 2 */
	public static final String TRAININGNO1_AdvanceLeadershipSkills = "2";
	/** Stress Management = 20 */
	public static final String TRAININGNO1_StressManagement = "20";
	/** Competency Based Interviewing Skills = 21 */
	public static final String TRAININGNO1_CompetencyBasedInterviewingSkills = "21";
	/** Business English Training = 22 */
	public static final String TRAININGNO1_BusinessEnglishTraining = "22";
	/** Brand Management = 23 */
	public static final String TRAININGNO1_BrandManagement = "23";
	/** Selling Skills for High Performance = 3 */
	public static final String TRAININGNO1_SellingSkillsForHighPerformance = "3";
	/** Managerial Effectiveness = 4 */
	public static final String TRAININGNO1_ManagerialEffectiveness = "4";
	/** Effective Supervisory Skills = 5 */
	public static final String TRAININGNO1_EffectiveSupervisorySkills = "5";
	/** Mid Manager Development Training = 6 */
	public static final String TRAININGNO1_MidManagerDevelopmentTraining = "6";
	/** Effective Negotiation Skills = 7 */
	public static final String TRAININGNO1_EffectiveNegotiationSkills = "7";
	/** Effective Communication Skills = 8 */
	public static final String TRAININGNO1_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO1_TrainingOfTrainersTOT = "9";

	/**
	 * Set TrainingNo1.
	 * 
	 * @param TrainingNo1 TrainingNo1
	 */
	public void setTrainingNo1(String TrainingNo1) {

		set_Value(COLUMNNAME_TrainingNo1, TrainingNo1);
	}

	/**
	 * Get TrainingNo1.
	 * 
	 * @return TrainingNo1
	 */
	public String getTrainingNo1() {
		return (String) get_Value(COLUMNNAME_TrainingNo1);
	}

	/** Business &amp; People Leadership Excellence = 1 */
	public static final String TRAININGNO2_BusinessPeopleLeadershipExcellence = "1";
	/** Supply Chain Management &amp; Procurement Strategy = 10 */
	public static final String TRAININGNO2_SupplyChainManagementProcurementStrategy = "10";
	/** Logistics, Inventory &amp; Store Management = 11 */
	public static final String TRAININGNO2_LogisticsInventoryStoreManagement = "11";
	/** Export- Import Management = 12 */
	public static final String TRAININGNO2_Export_ImportManagement = "12";
	/** Financial Management &amp; Analysis = 13 */
	public static final String TRAININGNO2_FinancialManagementAnalysis = "13";
	/** Coaching for Excellence = 14 */
	public static final String TRAININGNO2_CoachingForExcellence = "14";
	/** Effective Performance Management = 15 */
	public static final String TRAININGNO2_EffectivePerformanceManagement = "15";
	/** Increasing Efficiency by using Excel = 16 */
	public static final String TRAININGNO2_IncreasingEfficiencyByUsingExcel = "16";
	/** Project Management = 17 */
	public static final String TRAININGNO2_ProjectManagement = "17";
	/** Finance for Non- Finance Manager = 18 */
	public static final String TRAININGNO2_FinanceForNon_FinanceManager = "18";
	/** VAT &amp; Customs Management = 19 */
	public static final String TRAININGNO2_VATCustomsManagement = "19";
	/** Advance Leadership Skills = 2 */
	public static final String TRAININGNO2_AdvanceLeadershipSkills = "2";
	/** Stress Management = 20 */
	public static final String TRAININGNO2_StressManagement = "20";
	/** Competency Based Interviewing Skills = 21 */
	public static final String TRAININGNO2_CompetencyBasedInterviewingSkills = "21";
	/** Business English Training = 22 */
	public static final String TRAININGNO2_BusinessEnglishTraining = "22";
	/** Brand Management = 23 */
	public static final String TRAININGNO2_BrandManagement = "23";
	/** Selling Skills for High Performance = 3 */
	public static final String TRAININGNO2_SellingSkillsForHighPerformance = "3";
	/** Managerial Effectiveness = 4 */
	public static final String TRAININGNO2_ManagerialEffectiveness = "4";
	/** Effective Supervisory Skills = 5 */
	public static final String TRAININGNO2_EffectiveSupervisorySkills = "5";
	/** Mid Manager Development Training = 6 */
	public static final String TRAININGNO2_MidManagerDevelopmentTraining = "6";
	/** Effective Negotiation Skills = 7 */
	public static final String TRAININGNO2_EffectiveNegotiationSkills = "7";
	/** Effective Communication Skills = 8 */
	public static final String TRAININGNO2_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO2_TrainingOfTrainersTOT = "9";

	/**
	 * Set TrainingNo2.
	 * 
	 * @param TrainingNo2 TrainingNo2
	 */
	public void setTrainingNo2(String TrainingNo2) {

		set_Value(COLUMNNAME_TrainingNo2, TrainingNo2);
	}

	/**
	 * Get TrainingNo2.
	 * 
	 * @return TrainingNo2
	 */
	public String getTrainingNo2() {
		return (String) get_Value(COLUMNNAME_TrainingNo2);
	}

	/** Business &amp; People Leadership Excellence = 1 */
	public static final String TRAININGNO3_BusinessPeopleLeadershipExcellence = "1";
	/** Supply Chain Management &amp; Procurement Strategy = 10 */
	public static final String TRAININGNO3_SupplyChainManagementProcurementStrategy = "10";
	/** Logistics, Inventory &amp; Store Management = 11 */
	public static final String TRAININGNO3_LogisticsInventoryStoreManagement = "11";
	/** Export- Import Management = 12 */
	public static final String TRAININGNO3_Export_ImportManagement = "12";
	/** Financial Management &amp; Analysis = 13 */
	public static final String TRAININGNO3_FinancialManagementAnalysis = "13";
	/** Coaching for Excellence = 14 */
	public static final String TRAININGNO3_CoachingForExcellence = "14";
	/** Effective Performance Management = 15 */
	public static final String TRAININGNO3_EffectivePerformanceManagement = "15";
	/** Increasing Efficiency by using Excel = 16 */
	public static final String TRAININGNO3_IncreasingEfficiencyByUsingExcel = "16";
	/** Project Management = 17 */
	public static final String TRAININGNO3_ProjectManagement = "17";
	/** Finance for Non- Finance Manager = 18 */
	public static final String TRAININGNO3_FinanceForNon_FinanceManager = "18";
	/** VAT &amp; Customs Management = 19 */
	public static final String TRAININGNO3_VATCustomsManagement = "19";
	/** Advance Leadership Skills = 2 */
	public static final String TRAININGNO3_AdvanceLeadershipSkills = "2";
	/** Stress Management = 20 */
	public static final String TRAININGNO3_StressManagement = "20";
	/** Competency Based Interviewing Skills = 21 */
	public static final String TRAININGNO3_CompetencyBasedInterviewingSkills = "21";
	/** Business English Training = 22 */
	public static final String TRAININGNO3_BusinessEnglishTraining = "22";
	/** Brand Management = 23 */
	public static final String TRAININGNO3_BrandManagement = "23";
	/** Selling Skills for High Performance = 3 */
	public static final String TRAININGNO3_SellingSkillsForHighPerformance = "3";
	/** Managerial Effectiveness = 4 */
	public static final String TRAININGNO3_ManagerialEffectiveness = "4";
	/** Effective Supervisory Skills = 5 */
	public static final String TRAININGNO3_EffectiveSupervisorySkills = "5";
	/** Mid Manager Development Training = 6 */
	public static final String TRAININGNO3_MidManagerDevelopmentTraining = "6";
	/** Effective Negotiation Skills = 7 */
	public static final String TRAININGNO3_EffectiveNegotiationSkills = "7";
	/** Effective Communication Skills = 8 */
	public static final String TRAININGNO3_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO3_TrainingOfTrainersTOT = "9";

	/**
	 * Set TrainingNo3.
	 * 
	 * @param TrainingNo3 TrainingNo3
	 */
	public void setTrainingNo3(String TrainingNo3) {

		set_Value(COLUMNNAME_TrainingNo3, TrainingNo3);
	}

	/**
	 * Get TrainingNo3.
	 * 
	 * @return TrainingNo3
	 */
	public String getTrainingNo3() {
		return (String) get_Value(COLUMNNAME_TrainingNo3);
	}

	/** Business &amp; People Leadership Excellence = 1 */
	public static final String TRAININGNO4_BusinessPeopleLeadershipExcellence = "1";
	/** Supply Chain Management &amp; Procurement Strategy = 10 */
	public static final String TRAININGNO4_SupplyChainManagementProcurementStrategy = "10";
	/** Logistics, Inventory &amp; Store Management = 11 */
	public static final String TRAININGNO4_LogisticsInventoryStoreManagement = "11";
	/** Export- Import Management = 12 */
	public static final String TRAININGNO4_Export_ImportManagement = "12";
	/** Financial Management &amp; Analysis = 13 */
	public static final String TRAININGNO4_FinancialManagementAnalysis = "13";
	/** Coaching for Excellence = 14 */
	public static final String TRAININGNO4_CoachingForExcellence = "14";
	/** Effective Performance Management = 15 */
	public static final String TRAININGNO4_EffectivePerformanceManagement = "15";
	/** Increasing Efficiency by using Excel = 16 */
	public static final String TRAININGNO4_IncreasingEfficiencyByUsingExcel = "16";
	/** Project Management = 17 */
	public static final String TRAININGNO4_ProjectManagement = "17";
	/** Finance for Non- Finance Manager = 18 */
	public static final String TRAININGNO4_FinanceForNon_FinanceManager = "18";
	/** VAT &amp; Customs Management = 19 */
	public static final String TRAININGNO4_VATCustomsManagement = "19";
	/** Advance Leadership Skills = 2 */
	public static final String TRAININGNO4_AdvanceLeadershipSkills = "2";
	/** Stress Management = 20 */
	public static final String TRAININGNO4_StressManagement = "20";
	/** Competency Based Interviewing Skills = 21 */
	public static final String TRAININGNO4_CompetencyBasedInterviewingSkills = "21";
	/** Business English Training = 22 */
	public static final String TRAININGNO4_BusinessEnglishTraining = "22";
	/** Brand Management = 23 */
	public static final String TRAININGNO4_BrandManagement = "23";
	/** Selling Skills for High Performance = 3 */
	public static final String TRAININGNO4_SellingSkillsForHighPerformance = "3";
	/** Managerial Effectiveness = 4 */
	public static final String TRAININGNO4_ManagerialEffectiveness = "4";
	/** Effective Supervisory Skills = 5 */
	public static final String TRAININGNO4_EffectiveSupervisorySkills = "5";
	/** Mid Manager Development Training = 6 */
	public static final String TRAININGNO4_MidManagerDevelopmentTraining = "6";
	/** Effective Negotiation Skills = 7 */
	public static final String TRAININGNO4_EffectiveNegotiationSkills = "7";
	/** Effective Communication Skills = 8 */
	public static final String TRAININGNO4_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO4_TrainingOfTrainersTOT = "9";

	/**
	 * Set TrainingNo4.
	 * 
	 * @param TrainingNo4 TrainingNo4
	 */
	public void setTrainingNo4(String TrainingNo4) {

		set_Value(COLUMNNAME_TrainingNo4, TrainingNo4);
	}

	/**
	 * Get TrainingNo4.
	 * 
	 * @return TrainingNo4
	 */
	public String getTrainingNo4() {
		return (String) get_Value(COLUMNNAME_TrainingNo4);
	}

	/**
	 * Set Search Key.
	 * 
	 * @param Value Search key for the record in the format required - must be
	 *              unique
	 */
	public void setValue(String Value) {
		set_Value(COLUMNNAME_Value, Value);
	}

	/**
	 * Get Search Key.
	 * 
	 * @return Search key for the record in the format required - must be unique
	 */
	public String getValue() {
		return (String) get_Value(COLUMNNAME_Value);
	}

	/**
	 * Set manualscore.
	 * 
	 * @param manualscore manualscore
	 */
	public void setmanualscore(BigDecimal manualscore) {
		set_Value(COLUMNNAME_manualscore, manualscore);
	}

	/**
	 * Get manualscore.
	 * 
	 * @return manualscore
	 */
	public BigDecimal getmanualscore() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_manualscore);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}

	/**
	 * Set proposedDesig_ID.
	 * 
	 * @param proposedDesig_ID proposedDesig_ID
	 */
	public void setproposedDesig_ID(int proposedDesig_ID) {
		if (proposedDesig_ID < 1)
			set_Value(COLUMNNAME_proposedDesig_ID, null);
		else
			set_Value(COLUMNNAME_proposedDesig_ID, Integer.valueOf(proposedDesig_ID));
	}

	/**
	 * Get proposedDesig_ID.
	 * 
	 * @return proposedDesig_ID
	 */
	public int getproposedDesig_ID() {
		Integer ii = (Integer) get_Value(COLUMNNAME_proposedDesig_ID);
		if (ii == null)
			return 0;
		return ii.intValue();
	}

	/** Disagree = N */
	public static final String REMARKS_Disagree = "N";
	/** Agree = Y */
	public static final String REMARKS_Agree = "Y";

	/**
	 * Set remarks.
	 * 
	 * @param remarks remarks
	 */
	public void setremarks(String remarks) {

		set_Value(COLUMNNAME_remarks, remarks);
	}

	/**
	 * Get remarks.
	 * 
	 * @return remarks
	 */
	public String getremarks() {
		return (String) get_Value(COLUMNNAME_remarks);
	}

	/**
	 * Set supervisorcomments.
	 * 
	 * @param supervisorcomments supervisorcomments
	 */
	public void setsupervisorcomments(String supervisorcomments) {
		set_Value(COLUMNNAME_supervisorcomments, supervisorcomments);
	}

	/**
	 * Get supervisorcomments.
	 * 
	 * @return supervisorcomments
	 */
	public String getsupervisorcomments() {
		return (String) get_Value(COLUMNNAME_supervisorcomments);
	}

	//
	public static final String COLUMNNAME_Comments = "Comments";

	public void setComments(String Comments) {
		set_Value(COLUMNNAME_Comments, Comments);
	}

	public String getComments() {
		return (String) get_Value(COLUMNNAME_Comments);
	}

	//
	public static final String COLUMNNAME_TotalSelfBScore = "TotalSelfBScore";
	public void setTotalSelfBScore(BigDecimal TotalSelfBScore) {
		set_Value(COLUMNNAME_TotalSelfBScore, TotalSelfBScore);
	}

	public BigDecimal getTotalSelfBScore() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_TotalSelfBScore);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	
	public static final String COLUMNNAME_ReviewerScore = "ReviewerScore";
	public void setReviewerScore(BigDecimal ReviewerScore) {
		set_Value(COLUMNNAME_ReviewerScore, ReviewerScore);
	}
	public BigDecimal getReviewerScore() {
		BigDecimal bd = (BigDecimal) get_Value(COLUMNNAME_ReviewerScore);
		if (bd == null)
			return Env.ZERO;
		return bd;
	}
	//
	public static final String COLUMNNAME_FinalReview = "FinalReview";

	public void setFinalReview(String FinalReview) {
		set_Value(COLUMNNAME_FinalReview, FinalReview);
	}

	public String getFinalReview() {
		return (String) get_Value(COLUMNNAME_FinalReview);
	}
	//
}