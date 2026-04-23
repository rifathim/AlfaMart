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
package org.sysnova.hr.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import org.compiere.model.*;
import org.compiere.util.KeyNamePair;

/** Generated Interface for HR_Education
 *  @author iDempiere (generated) 
 *  @version Release 12
 */
@SuppressWarnings("all")
public interface I_HR_Education 
{

    /** TableName=HR_Education */
    public static final String Table_Name = "HR_Education";

    /** AD_Table_ID=1000092 */
    public static final int Table_ID = MTable.getTable_ID(Table_Name);

    KeyNamePair Model = new KeyNamePair(Table_ID, Table_Name);

    /** AccessLevel = 3 - Client - Org 
     */
    BigDecimal accessLevel = BigDecimal.valueOf(3);

    /** Load Meta Data */

    /** Column name AD_Client_ID */
    public static final String COLUMNNAME_AD_Client_ID = "AD_Client_ID";

	/** Get Tenant.
	  * Tenant for this installation.
	  */
	public int getAD_Client_ID();

    /** Column name AD_Org_ID */
    public static final String COLUMNNAME_AD_Org_ID = "AD_Org_ID";

	/** Set Organization.
	  * Organizational entity within tenant
	  */
	public void setAD_Org_ID (int AD_Org_ID);

	/** Get Organization.
	  * Organizational entity within tenant
	  */
	public int getAD_Org_ID();

    /** Column name BoardorUniversity */
    public static final String COLUMNNAME_BoardorUniversity = "BoardorUniversity";

	/** Set Board/University	  */
	public void setBoardorUniversity (String BoardorUniversity);

	/** Get Board/University	  */
	public String getBoardorUniversity();

    /** Column name C_BPartner_ID */
    public static final String COLUMNNAME_C_BPartner_ID = "C_BPartner_ID";

	/** Set Business Partner.
	  * Identifies a Business Partner
	  */
	public void setC_BPartner_ID (int C_BPartner_ID);

	/** Get Business Partner.
	  * Identifies a Business Partner
	  */
	public int getC_BPartner_ID();

	public org.compiere.model.I_C_BPartner getC_BPartner() throws RuntimeException;

    /** Column name ClassOrGrade */
    public static final String COLUMNNAME_ClassOrGrade = "ClassOrGrade";

	/** Set ClassOrGrade	  */
	public void setClassOrGrade (String ClassOrGrade);

	/** Get ClassOrGrade	  */
	public String getClassOrGrade();

    /** Column name Created */
    public static final String COLUMNNAME_Created = "Created";

	/** Get Created.
	  * Date this record was created
	  */
	public Timestamp getCreated();

    /** Column name CreatedBy */
    public static final String COLUMNNAME_CreatedBy = "CreatedBy";

	/** Get Created By.
	  * User who created this records
	  */
	public int getCreatedBy();

    /** Column name DegreeName */
    public static final String COLUMNNAME_DegreeName = "DegreeName";

	/** Set DegreeName	  */
	public void setDegreeName (String DegreeName);

	/** Get DegreeName	  */
	public String getDegreeName();

    /** Column name EducationGroup */
    public static final String COLUMNNAME_EducationGroup = "EducationGroup";

	/** Set EducationGroup	  */
	public void setEducationGroup (String EducationGroup);

	/** Get EducationGroup	  */
	public String getEducationGroup();

    /** Column name Education_Level */
    public static final String COLUMNNAME_Education_Level = "Education_Level";

	/** Set Education_Level	  */
	public void setEducation_Level (String Education_Level);

	/** Get Education_Level	  */
	public String getEducation_Level();

    /** Column name Educational_Institute_Name */
    public static final String COLUMNNAME_Educational_Institute_Name = "Educational_Institute_Name";

	/** Set Educational_Institute_Name	  */
	public void setEducational_Institute_Name (String Educational_Institute_Name);

	/** Get Educational_Institute_Name	  */
	public String getEducational_Institute_Name();

    /** Column name HR_Education_ID */
    public static final String COLUMNNAME_HR_Education_ID = "HR_Education_ID";

	/** Set HR_Education	  */
	public void setHR_Education_ID (int HR_Education_ID);

	/** Get HR_Education	  */
	public int getHR_Education_ID();

    /** Column name HR_Education_UU */
    public static final String COLUMNNAME_HR_Education_UU = "HR_Education_UU";

	/** Set HR_Education_UU	  */
	public void setHR_Education_UU (String HR_Education_UU);

	/** Get HR_Education_UU	  */
	public String getHR_Education_UU();

    /** Column name HR_Employee_ID */
    public static final String COLUMNNAME_HR_Employee_ID = "HR_Employee_ID";

	/** Set Payroll Employee	  */
	public void setHR_Employee_ID (int HR_Employee_ID);

	/** Get Payroll Employee	  */
	public int getHR_Employee_ID();

	public org.eevolution.model.I_HR_Employee getHR_Employee() throws RuntimeException;

    /** Column name IsActive */
    public static final String COLUMNNAME_IsActive = "IsActive";

	/** Set Active.
	  * The record is active in the system
	  */
	public void setIsActive (boolean IsActive);

	/** Get Active.
	  * The record is active in the system
	  */
	public boolean isActive();

    /** Column name IsVerified */
    public static final String COLUMNNAME_IsVerified = "IsVerified";

	/** Set Verified.
	  * The BOM configuration has been verified
	  */
	public void setIsVerified (boolean IsVerified);

	/** Get Verified.
	  * The BOM configuration has been verified
	  */
	public boolean isVerified();

    /** Column name MajorSubject */
    public static final String COLUMNNAME_MajorSubject = "MajorSubject";

	/** Set MajorSubject	  */
	public void setMajorSubject (String MajorSubject);

	/** Get MajorSubject	  */
	public String getMajorSubject();

    /** Column name Mark_CGPA_Obtained */
    public static final String COLUMNNAME_Mark_CGPA_Obtained = "Mark_CGPA_Obtained";

	/** Set Mark_CGPA_Obtained	  */
	public void setMark_CGPA_Obtained (BigDecimal Mark_CGPA_Obtained);

	/** Get Mark_CGPA_Obtained	  */
	public BigDecimal getMark_CGPA_Obtained();

    /** Column name Mark_CGPA_Scale */
    public static final String COLUMNNAME_Mark_CGPA_Scale = "Mark_CGPA_Scale";

	/** Set Mark_CGPA_Scale	  */
	public void setMark_CGPA_Scale (BigDecimal Mark_CGPA_Scale);

	/** Get Mark_CGPA_Scale	  */
	public BigDecimal getMark_CGPA_Scale();

    /** Column name ProfessionalDegree */
    public static final String COLUMNNAME_ProfessionalDegree = "ProfessionalDegree";

	/** Set Professional Degree	  */
	public void setProfessionalDegree (String ProfessionalDegree);

	/** Get Professional Degree	  */
	public String getProfessionalDegree();

    /** Column name Updated */
    public static final String COLUMNNAME_Updated = "Updated";

	/** Get Updated.
	  * Date this record was updated
	  */
	public Timestamp getUpdated();

    /** Column name UpdatedBy */
    public static final String COLUMNNAME_UpdatedBy = "UpdatedBy";

	/** Get Updated By.
	  * User who updated this records
	  */
	public int getUpdatedBy();

    /** Column name Value */
    public static final String COLUMNNAME_Value = "Value";

	/** Set Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public void setValue (String Value);

	/** Get Search Key.
	  * Search key for the record in the format required - must be unique
	  */
	public String getValue();

    /** Column name YearOfPassing */
    public static final String COLUMNNAME_YearOfPassing = "YearOfPassing";

	/** Set YearOfPassing	  */
	public void setYearOfPassing (Timestamp YearOfPassing);

	/** Get YearOfPassing	  */
	public Timestamp getYearOfPassing();
}
