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

import java.sql.ResultSet;
import java.util.Properties;
import org.compiere.model.*;

/** Generated Model for T_HR_KPI_Training
 *  @author iDempiere (generated)
 *  @version Release 12 - $Id$ */
@org.adempiere.base.Model(table="T_HR_KPI_Training")
public class X_T_HR_KPI_Training extends PO implements I_T_HR_KPI_Training, I_Persistent
{

	/**
	 *
	 */
	private static final long serialVersionUID = 20250902L;

    /** Standard Constructor */
    public X_T_HR_KPI_Training (Properties ctx, int T_HR_KPI_Training_ID, String trxName)
    {
      super (ctx, T_HR_KPI_Training_ID, trxName);
      /** if (T_HR_KPI_Training_ID == 0)
        {
			setT_HR_KPI_Training_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_KPI_Training (Properties ctx, int T_HR_KPI_Training_ID, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_KPI_Training_ID, trxName, virtualColumns);
      /** if (T_HR_KPI_Training_ID == 0)
        {
			setT_HR_KPI_Training_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_KPI_Training (Properties ctx, String T_HR_KPI_Training_UU, String trxName)
    {
      super (ctx, T_HR_KPI_Training_UU, trxName);
      /** if (T_HR_KPI_Training_UU == null)
        {
			setT_HR_KPI_Training_ID (0);
			setValue (null);
        } */
    }

    /** Standard Constructor */
    public X_T_HR_KPI_Training (Properties ctx, String T_HR_KPI_Training_UU, String trxName, String ... virtualColumns)
    {
      super (ctx, T_HR_KPI_Training_UU, trxName, virtualColumns);
      /** if (T_HR_KPI_Training_UU == null)
        {
			setT_HR_KPI_Training_ID (0);
			setValue (null);
        } */
    }

    /** Load Constructor */
    public X_T_HR_KPI_Training (Properties ctx, ResultSet rs, String trxName)
    {
      super (ctx, rs, trxName);
    }

    /** AccessLevel
      * @return 3 - Client - Org
      */
    protected int get_AccessLevel()
    {
      return accessLevel.intValue();
    }

    /** Load Meta Data */
    protected POInfo initPO (Properties ctx)
    {
      POInfo poi = POInfo.getPOInfo (ctx, Table_ID, get_TrxName());
      return poi;
    }

    public String toString()
    {
      StringBuilder sb = new StringBuilder ("X_T_HR_KPI_Training[")
        .append(get_ID()).append("]");
      return sb.toString();
    }

	/** Set Status1.
		@param Status1 Status1
	*/
	public void setStatus1 (String Status1)
	{
		set_Value (COLUMNNAME_Status1, Status1);
	}

	/** Get Status1.
		@return Status1	  */
	public String getStatus1()
	{
		return (String)get_Value(COLUMNNAME_Status1);
	}

	/** Set Status2.
		@param Status2 Status2
	*/
	public void setStatus2 (String Status2)
	{
		set_Value (COLUMNNAME_Status2, Status2);
	}

	/** Get Status2.
		@return Status2	  */
	public String getStatus2()
	{
		return (String)get_Value(COLUMNNAME_Status2);
	}

	/** Set Status3.
		@param Status3 Status3
	*/
	public void setStatus3 (String Status3)
	{
		set_Value (COLUMNNAME_Status3, Status3);
	}

	/** Get Status3.
		@return Status3	  */
	public String getStatus3()
	{
		return (String)get_Value(COLUMNNAME_Status3);
	}

	/** Set Status4.
		@param Status4 Status4
	*/
	public void setStatus4 (String Status4)
	{
		set_Value (COLUMNNAME_Status4, Status4);
	}

	/** Get Status4.
		@return Status4	  */
	public String getStatus4()
	{
		return (String)get_Value(COLUMNNAME_Status4);
	}

	/** Set T_HR_KPI_Training.
		@param T_HR_KPI_Training_ID T_HR_KPI_Training
	*/
	public void setT_HR_KPI_Training_ID (int T_HR_KPI_Training_ID)
	{
		if (T_HR_KPI_Training_ID < 1)
			set_ValueNoCheck (COLUMNNAME_T_HR_KPI_Training_ID, null);
		else
			set_ValueNoCheck (COLUMNNAME_T_HR_KPI_Training_ID, Integer.valueOf(T_HR_KPI_Training_ID));
	}

	/** Get T_HR_KPI_Training.
		@return T_HR_KPI_Training	  */
	public int getT_HR_KPI_Training_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_HR_KPI_Training_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set T_HR_KPI_Training_UU.
		@param T_HR_KPI_Training_UU T_HR_KPI_Training_UU
	*/
	public void setT_HR_KPI_Training_UU (String T_HR_KPI_Training_UU)
	{
		set_Value (COLUMNNAME_T_HR_KPI_Training_UU, T_HR_KPI_Training_UU);
	}

	/** Get T_HR_KPI_Training_UU.
		@return T_HR_KPI_Training_UU	  */
	public String getT_HR_KPI_Training_UU()
	{
		return (String)get_Value(COLUMNNAME_T_HR_KPI_Training_UU);
	}

	public I_T_KPIEmployee getT_KPIEmployee() throws RuntimeException
	{
		return (I_T_KPIEmployee)MTable.get(getCtx(), I_T_KPIEmployee.Table_ID)
			.getPO(getT_KPIEmployee_ID(), get_TrxName());
	}

	/** Set T_KPIEmployee.
		@param T_KPIEmployee_ID T_KPIEmployee
	*/
	public void setT_KPIEmployee_ID (int T_KPIEmployee_ID)
	{
		if (T_KPIEmployee_ID < 1)
			set_Value (COLUMNNAME_T_KPIEmployee_ID, null);
		else
			set_Value (COLUMNNAME_T_KPIEmployee_ID, Integer.valueOf(T_KPIEmployee_ID));
	}

	/** Get T_KPIEmployee.
		@return T_KPIEmployee	  */
	public int getT_KPIEmployee_ID()
	{
		Integer ii = (Integer)get_Value(COLUMNNAME_T_KPIEmployee_ID);
		if (ii == null)
			 return 0;
		return ii.intValue();
	}

	/** Set TraingOther1.
		@param TraingOther1 TraingOther1
	*/
	public void setTraingOther1 (String TraingOther1)
	{
		set_Value (COLUMNNAME_TraingOther1, TraingOther1);
	}

	/** Get TraingOther1.
		@return TraingOther1	  */
	public String getTraingOther1()
	{
		return (String)get_Value(COLUMNNAME_TraingOther1);
	}

	/** Set TraingOther2.
		@param TraingOther2 TraingOther2
	*/
	public void setTraingOther2 (String TraingOther2)
	{
		set_Value (COLUMNNAME_TraingOther2, TraingOther2);
	}

	/** Get TraingOther2.
		@return TraingOther2	  */
	public String getTraingOther2()
	{
		return (String)get_Value(COLUMNNAME_TraingOther2);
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
	/** Increasing Efficiency by using  Excel = 16 */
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
	/** Effective Communication Skills  = 8 */
	public static final String TRAININGNO1_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO1_TrainingOfTrainersTOT = "9";
	/** Set TrainingNo1.
		@param TrainingNo1 TrainingNo1
	*/
	public void setTrainingNo1 (String TrainingNo1)
	{

		set_Value (COLUMNNAME_TrainingNo1, TrainingNo1);
	}

	/** Get TrainingNo1.
		@return TrainingNo1	  */
	public String getTrainingNo1()
	{
		return (String)get_Value(COLUMNNAME_TrainingNo1);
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
	/** Increasing Efficiency by using  Excel = 16 */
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
	/** Effective Communication Skills  = 8 */
	public static final String TRAININGNO2_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO2_TrainingOfTrainersTOT = "9";
	/** Set TrainingNo2.
		@param TrainingNo2 TrainingNo2
	*/
	public void setTrainingNo2 (String TrainingNo2)
	{

		set_Value (COLUMNNAME_TrainingNo2, TrainingNo2);
	}

	/** Get TrainingNo2.
		@return TrainingNo2	  */
	public String getTrainingNo2()
	{
		return (String)get_Value(COLUMNNAME_TrainingNo2);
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
	/** Increasing Efficiency by using  Excel = 16 */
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
	/** Effective Communication Skills  = 8 */
	public static final String TRAININGNO3_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO3_TrainingOfTrainersTOT = "9";
	/** Set TrainingNo3.
		@param TrainingNo3 TrainingNo3
	*/
	public void setTrainingNo3 (String TrainingNo3)
	{

		set_Value (COLUMNNAME_TrainingNo3, TrainingNo3);
	}

	/** Get TrainingNo3.
		@return TrainingNo3	  */
	public String getTrainingNo3()
	{
		return (String)get_Value(COLUMNNAME_TrainingNo3);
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
	/** Increasing Efficiency by using  Excel = 16 */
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
	/** Effective Communication Skills  = 8 */
	public static final String TRAININGNO4_EffectiveCommunicationSkills = "8";
	/** Training of Trainers ( TOT) = 9 */
	public static final String TRAININGNO4_TrainingOfTrainersTOT = "9";
	/** Set TrainingNo4.
		@param TrainingNo4 TrainingNo4
	*/
	public void setTrainingNo4 (String TrainingNo4)
	{

		set_Value (COLUMNNAME_TrainingNo4, TrainingNo4);
	}

	/** Get TrainingNo4.
		@return TrainingNo4	  */
	public String getTrainingNo4()
	{
		return (String)get_Value(COLUMNNAME_TrainingNo4);
	}

	/** Set Search Key.
		@param Value Search key for the record in the format required - must be unique
	*/
	public void setValue (String Value)
	{
		set_Value (COLUMNNAME_Value, Value);
	}

	/** Get Search Key.
		@return Search key for the record in the format required - must be unique
	  */
	public String getValue()
	{
		return (String)get_Value(COLUMNNAME_Value);
	}
}