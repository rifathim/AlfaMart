/**
 * 
 */
package org.sysnova.fixedasset.model;

import java.util.Properties;

import org.adempiere.base.IColumnCallout;
import org.adempiere.model.GridTabWrapper;
import org.compiere.model.CalloutEngine;
import org.compiere.model.GridField;
import org.compiere.model.GridTab;
import org.compiere.model.I_A_Asset_Transfer;
import org.compiere.model.MAccount;
import org.compiere.model.MAssetAcct;
import org.compiere.model.MAssetTransfer;
import org.compiere.model.X_C_ValidCombination;
import org.compiere.util.CLogger;
import org.idempiere.fa.model.CalloutA_Asset_Transfer;




/**
 * @author Anca Bradau, www.arhipac.ro
 *
 */
//2025-12-23 start by shanzida 
public class CalloutA_Asset_TransferNew implements IColumnCallout {

	CLogger log = CLogger.getCLogger(CalloutA_Asset_TransferNew.class);
	
	@Override
	public String start(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value, Object oldValue) {

		if (mField.getColumnName().equals(MAssetTransfer.COLUMNNAME_AD_Org_ID)) {
			if (mField.getValue() != null) {
				if (value != null) {
					return OrgChange(ctx, WindowNo, mTab, mField, value);
				}
			}
		}

	    if (MAssetTransfer.COLUMNNAME_A_Asset_ID.equals(mField.getColumnName())) {
	        return asset(ctx, WindowNo, mTab, mField, value);
	    }

	    if (MAssetTransfer.COLUMNNAME_DateDoc.equals(mField.getColumnName())) {
	        return dateDoc(ctx, WindowNo, mTab, mField, value);
	    }

	    return "";
	}
	//end by shanzida  2025-12-23 
//public class CalloutA_Asset_TransferNew extends CalloutA_Asset_Transfer{ //stop by shanzida 2025-12-23
	static int AD_Org_ID=0;
	
	//@Override
	public String asset(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
	    I_A_Asset_Transfer model = GridTabWrapper.create(mTab, I_A_Asset_Transfer.class);
	    if (model.getA_Asset_ID() <= 0)
	    {
	    	return "";
	    }
    	MAssetAcct acct = MAssetAcct.forA_Asset_ID(ctx,model.getC_AcctSchema_ID(),  model.getA_Asset_ID(), model.getPostingType(), model.getDateAcct(), null);
    	if (acct == null)
    	{
    		return "@NotFound@ @A_Asset_Acct_ID@";
    	}
    	/////
    	int orgid = acct.getAD_Org_ID();
    	X_C_ValidCombination vc1 =new X_C_ValidCombination(ctx, acct.getA_Asset_Acct(), null);
    	MAccount Asset_Acct = MAccount.get(ctx, model.getAD_Client_ID(), orgid,model.getC_AcctSchema_ID(), 
    			vc1.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
    	
    	X_C_ValidCombination vc2 =new X_C_ValidCombination(ctx, acct.getA_Accumdepreciation_Acct(), null);
    	MAccount Accumdep_Acct = MAccount.get(ctx, model.getAD_Client_ID(), orgid,model.getC_AcctSchema_ID(), 
    			vc2.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
    	
    	X_C_ValidCombination vc3 =new X_C_ValidCombination(ctx, acct.getA_Depreciation_Acct(), null);
    	MAccount Depr_Acct = MAccount.get(ctx, model.getAD_Client_ID(), orgid,model.getC_AcctSchema_ID(), 
    			vc3.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
    	
    	X_C_ValidCombination vc4 =new X_C_ValidCombination(ctx, acct.getA_Disposal_Revenue_Acct(), null);
    	MAccount Disposal_Rev_Acct = MAccount.get(ctx, model.getAD_Client_ID(), orgid,model.getC_AcctSchema_ID(), 
    			vc4.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
    	
    	X_C_ValidCombination vc5 =new X_C_ValidCombination(ctx, acct.getA_Disposal_Loss_Acct(), null);
    	MAccount Disposal_Loss_Acct = MAccount.get(ctx, model.getAD_Client_ID(), orgid,model.getC_AcctSchema_ID(), 
    			vc5.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
    	
    	model.setA_Asset_Acct(Asset_Acct.get_ID());
    	model.setA_Asset_New_Acct(Asset_Acct.get_ID());
    	
    	//Accumulated Depreciation Account
    	model.setA_Accumdepreciation_Acct(Accumdep_Acct.get_ID());
    	model.setA_Accumdepreciation_New_Acct(Accumdep_Acct.get_ID());
    	
    	//Depreciation Account
    	model.setA_Depreciation_Acct(Depr_Acct.get_ID());
    	model.setA_Depreciation_New_Acct(Depr_Acct.get_ID());
    	
    	//Disposal revenue
    	model.setA_Disposal_Revenue_Acct(Disposal_Rev_Acct.get_ID());
    	model.setA_Disposal_Revenue_New_Acct(Disposal_Rev_Acct.get_ID());
    	
    	//Disposal Loss Account
    	model.setA_Disposal_Loss_Acct(Disposal_Loss_Acct.get_ID());
    	model.setA_Disposal_Loss_New_Acct(Disposal_Loss_Acct.get_ID());
    	
    	//////
    	
    	// Asset Acct
    /*	model.setA_Asset_Acct(acct.getA_Asset_Acct());
    	model.setA_Asset_New_Acct(acct.getA_Asset_Acct());
    	
    	//Accumulated Depreciation Account
    	model.setA_Accumdepreciation_Acct(acct.getA_Accumdepreciation_Acct());
    	model.setA_Accumdepreciation_New_Acct(acct.getA_Accumdepreciation_Acct());
    	
    	//Depreciation Account
    	model.setA_Depreciation_Acct(acct.getA_Depreciation_Acct());
    	model.setA_Depreciation_New_Acct(acct.getA_Depreciation_Acct());
    	
    	//Disposal revenue
    	model.setA_Disposal_Revenue_Acct(acct.getA_Disposal_Revenue_Acct());
    	model.setA_Disposal_Revenue_New_Acct(acct.getA_Disposal_Revenue_Acct());
    	
    	//Disposal Loss Account
    	model.setA_Disposal_Loss_Acct(acct.getA_Disposal_Loss_Acct());
    	model.setA_Disposal_Loss_New_Acct(acct.getA_Disposal_Loss_Acct());
      */	
    	
		return "";
	}
	public String dateDoc(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
	{
		mTab.setValue(MAssetTransfer.COLUMNNAME_DateAcct, value);
		return "";
	}
	
	/// added by shyamal on 28-06-2021: by changing org acct should new change
			public String OrgChange(Properties ctx, int WindowNo, GridTab mTab, GridField mField, Object value)
			{
				Integer Org_ID = (Integer)value;
				if(Org_ID==null) return "";
				AD_Org_ID=Org_ID;
				
				//
			    I_A_Asset_Transfer model = GridTabWrapper.create(mTab, I_A_Asset_Transfer.class);
			    if (model.getA_Asset_ID() <= 0)
			    {
			    	return "";
			    }
		    	MAssetAcct acct = MAssetAcct.forA_Asset_ID(ctx,model.getC_AcctSchema_ID(),  model.getA_Asset_ID(), model.getPostingType(), model.getDateAcct(), null);
		    	if (acct == null)
		    	{
		    		return "@NotFound@ @A_Asset_Acct_ID@";
		    	}
		    	
		    	X_C_ValidCombination vc1 =new X_C_ValidCombination(ctx, acct.getA_Asset_Acct(), null);
		    	MAccount Asset_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID,model.getC_AcctSchema_ID(), 
		    			vc1.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
		    	
		    	X_C_ValidCombination vc2 =new X_C_ValidCombination(ctx, acct.getA_Accumdepreciation_Acct(), null);
		    	MAccount Accumdep_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID,model.getC_AcctSchema_ID(), 
		    			vc2.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
		    	
		    	X_C_ValidCombination vc3 =new X_C_ValidCombination(ctx, acct.getA_Depreciation_Acct(), null);
		    	MAccount Depr_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID,model.getC_AcctSchema_ID(), 
		    			vc3.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
		    	
		    	X_C_ValidCombination vc4 =new X_C_ValidCombination(ctx, acct.getA_Disposal_Revenue_Acct(), null);
		    	MAccount Disposal_Rev_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID,model.getC_AcctSchema_ID(), 
		    			vc4.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
		    	
		    	X_C_ValidCombination vc5 =new X_C_ValidCombination(ctx, acct.getA_Disposal_Loss_Acct(), null);
		    	MAccount Disposal_Loss_Acct = MAccount.get(ctx, model.getAD_Client_ID(), AD_Org_ID,model.getC_AcctSchema_ID(), 
		    			vc5.getAccount_ID(), 0, 0,0, 0, 0, 0, 0, 0, 0, 0, 0, 0,0,0);
		    	
		    	///
		    	// Asset Acct
		    	model.setA_Asset_New_Acct(Asset_Acct.get_ID());
		    	//Accumulated Depreciation Account
		    	model.setA_Accumdepreciation_New_Acct(Accumdep_Acct.get_ID());
		    	//Depreciation Account
		    	model.setA_Depreciation_New_Acct(Depr_Acct.get_ID());
		    	//Disposal revenue
		    	model.setA_Disposal_Revenue_New_Acct(Disposal_Rev_Acct.get_ID());
		    	//Disposal Loss Account
		    	model.setA_Disposal_Loss_New_Acct(Disposal_Loss_Acct.get_ID());
		      	
		    	
				return "";
			}
}

