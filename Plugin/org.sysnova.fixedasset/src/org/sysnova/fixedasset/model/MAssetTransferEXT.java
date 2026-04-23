/******************************************************************************
 * The contents of this file are subject to the  Compiere License  Version 1.1
 * ("License"); You may not use this file except in compliance with the License
 * You may obtain a copy of the License at http://www.compiere.org/license.html
 * Software distributed under the License is distributed on an  "AS IS"  basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License for
 * the specific language governing rights and limitations under the License.
 * The Original Code is             Compiere  ERP & CRM Smart Business Solution
 * The Initial Developer of the Original Code is Jorg Janke  and ComPiere, Inc.
 * Portions created by Jorg Janke are Copyright (C) 1999-2003 Jorg Janke, parts
 * created by ComPiere are Copyright (C) ComPiere, Inc.;   All Rights Reserved.
 * Contributor(s): ______________________________________.
 *****************************************************************************/
package org.sysnova.fixedasset.model;

import java.io.File;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.Properties;

import org.adempiere.exceptions.AdempiereException;
import org.compiere.model.MAsset;
import org.compiere.model.MAssetAcct;
import org.compiere.model.MAssetAddition;
import org.compiere.model.MAssetChange;
import org.compiere.model.MAssetTransfer;
import org.compiere.model.MDepreciationExp;
import org.compiere.model.MDepreciationWorkfile;
import org.compiere.model.MDocType;
import org.compiere.model.MPeriod;
import org.compiere.model.MRefList;
import org.compiere.model.ModelValidationEngine;
import org.compiere.model.ModelValidator;
import org.compiere.model.PO;
import org.compiere.process.DocAction;
import org.compiere.process.DocumentEngine;
import org.compiere.util.DB;
import org.compiere.util.Env;
import org.idempiere.fa.exceptions.AssetAlreadyDepreciatedException;


/**
 *  Asset Transfer Model
 * @author www.arhipac.ro
 *
 */
public class MAssetTransferEXT extends MAssetTransfer //implements DocAction
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 2997284714883099922L;
	/**	Just Prepared Flag			*/
	private boolean		m_justPrepared = false;
    
	public MAssetTransferEXT (Properties ctx, int X_A_Asset_Transfer_ID, String trxName)
    {
		super (ctx,X_A_Asset_Transfer_ID, trxName);
		if (X_A_Asset_Transfer_ID == 0)
		{
		    setDocStatus(DOCSTATUS_Drafted);
			setDocAction(DOCACTION_Complete);
			setProcessed(false);
		}
		
	}
	
	public MAssetTransferEXT (Properties ctx, ResultSet rs, String trxName)
	{
		super (ctx, rs, trxName);
	}
	
	
	public String getProcessMsg() {
		return m_processMsg;
	}
	private String m_processMsg = null;
	
	
	@Override
	public String completeIt()
	{
		
		m_processMsg = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_BEFORE_COMPLETE);
		if (m_processMsg != null)
			return DocAction.STATUS_Invalid;

		
		// create new MAssetAcct
		MAssetAcct assetAcctPrev = MAssetAcct.forA_Asset_ID(getCtx(),  getC_AcctSchema_ID(), getA_Asset_ID(), getPostingType(), getDateAcct(), get_TrxName());
		MAssetAcct assetAcct = new MAssetAcct(getCtx(), 0, get_TrxName());
		PO.copyValues(assetAcctPrev, assetAcct);
		assetAcct.setA_Asset_Acct(getA_Asset_New_Acct());
		assetAcct.setA_Accumdepreciation_Acct(getA_Accumdepreciation_New_Acct());
		//added by shyamal on 22-04-21
		assetAcct.setA_Depreciation_Acct(getA_Depreciation_New_Acct());
		assetAcct.setA_Disposal_Revenue_Acct(getA_Disposal_Revenue_New_Acct());
		assetAcct.setA_Disposal_Loss_Acct(getA_Disposal_Loss_New_Acct());
		//end shyamal on 22-04-21
		assetAcct.setValidFrom(getDateAcct());
		//shyamal added on 25-03-21
		assetAcct.setAD_Org_ID(getAD_Org_ID());
		//end shyamal
		assetAcct.saveEx();
		
		///
	/*	int asset_org_id=assetAcct.getA_Asset().getAD_Org_ID();
		int comb_org_id=getAccountOrgId(getA_Asset_Acct_Str());
		int comb_accum_org_id=getAccountOrgId(getA_Accumdepreciation_Acct_Str());
		int comb_dep_org_id=getAccountOrgId(getA_Depreciation_Acct_Str());
		int comb_rev_org_id=getAccountOrgId(getA_Disposal_Revenue_Acct());
		int comb_loss_org_id=getAccountOrgId(getA_Disposal_Loss_Acct());

		if(asset_org_id!=comb_org_id || asset_org_id!=comb_accum_org_id || asset_org_id!=comb_dep_org_id || asset_org_id!=comb_rev_org_id || asset_org_id!=comb_loss_org_id)
		{
			throw new AdempiereException("Combination organization is not matching with asset organization, Please change the combination");
		}
		
		int source_ParentOrgID=getParentOrgId(asset_org_id);
		int destination_ParentOrgID=getParentOrgId(getAD_Org_ID());
		if(source_ParentOrgID!=destination_ParentOrgID)
		{
			throw new AdempiereException("Transfer not possible,Because source and destination parent organiztion is different");
		}*/
		///
		@SuppressWarnings("unused")
		MDepreciationWorkfile wk = MDepreciationWorkfile.get(getCtx(), getA_Asset_ID(), getPostingType(), get_TrxName());
		/* commented out by @win, deprecating existing design
		wk.buildDepreciation();
		*/
		
		/// added by shyamal on 28-03-21
			MAssetChange change = new MAssetChange (getCtx(), 0, get_TrxName());
			change.setAD_Org_ID(getAD_Org_ID());
			change.setA_Asset_ID(getA_Asset_ID());
			change.setA_QTY_Current(wk.getA_QTY_Current());
			change.setChangeType("TRN");
			change.setTextDetails(MRefList.getListDescription (getCtx(),"A_Update_Type" , "TRN"));
			change.setPostingType(wk.getPostingType());
			change.setAssetValueAmt(wk.getA_Asset_Cost());
			change.setA_QTY_Current(wk.getA_QTY_Current());
			///change.setDateAcct(new Timestamp(System.currentTimeMillis()));
			change.setDateAcct(getDateAcct());
			change.setA_Asset_CreateDate(new Timestamp(System.currentTimeMillis()));
			change.setAD_User_ID(getCreatedBy());
			change.set_ValueOfColumn("A_Asset_Transfer_ID", (int)get_ID());
			change.saveEx();
			
			
			String additionSql="select a_asset_addition_id from a_asset_addition where a_asset_id="+getA_Asset_ID()+" and isactive='Y'";
			int additionID=DB.getSQLValue(get_TrxName(), additionSql);
			if(wk.getA_Depreciation_Workfile_ID()>0)
			{
				MAssetAddition addition=new MAssetAddition(getCtx(), additionID, get_TrxName());
			///	addition.setAD_Org_ID(getAD_Org_ID());
			///	addition.setM_Locator_ID(0);
			///	addition.save();
				
				MAsset asset=new MAsset(getCtx(),getA_Asset_ID(),get_TrxName());
				asset.setAD_Org_ID(getAD_Org_ID());
				asset.setM_Locator_ID(0);
				asset.save();
				
				wk.setAD_Org_ID(getAD_Org_ID());
				wk.save();

				String expSql="update A_Depreciation_Exp set ad_org_id="+getAD_Org_ID()+" where a_asset_id="+getA_Asset_ID()+" and processed='N'";
				DB.executeUpdate(expSql,get_TrxName());
			}
			else
			{
				m_processMsg = "No asset balance found";
				return DocAction.STATUS_Invalid;
			}
		
			/// end by shyamal on 28-03-21
		
		//	User Validation
		String valid = ModelValidationEngine.get().fireDocValidate(this, ModelValidator.TIMING_AFTER_COMPLETE);
		if (valid != null)
		{
			m_processMsg = valid;
			return DocAction.STATUS_Invalid;
		}

		setProcessed(true);
		setDocAction(DOCACTION_Close);
		return DocAction.STATUS_Completed;
	}
	
	
	
}	//	MAssetTransfer
