/******************************************************************************
 * The contents of this file are subject to the   Compiere License  Version 1.1
 * ("License"); You may not use this file except in compliance with the License
 * You may obtain a copy of the License at http://www.compiere.org/license.html
 * Software distributed under the License is distributed on an  "AS IS"  basis,
 * WITHOUT WARRANTY OF ANY KIND, either express or implied. See the License for
 * the specific language governing rights and limitations under the License.
 * The Original Code is                  Compiere  ERP & CRM  Business Solution
 * The Initial Developer of the Original Code is Jorg Janke  and ComPiere, Inc.
 *
 * Copyright (C) 2005 Robert KLEIN. robeklein@gmail.com * 
 * Contributor(s): ______________________________________.
 *****************************************************************************/
package org.sysnova.fixedasset.process;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;

import org.compiere.model.MAsset;
import org.compiere.model.MAssetAddition;
import org.compiere.model.MDepreciationWorkfile;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

/**
 *	Create Depreciation Forecast
 *	
 *  @author shyamal@sysnova.com
 */

public class CreateFADepForecast extends SvrProcess
{

	private int m_A_Asset_ID = 0;
	private int m_A_Asset_Group_ID = 0;
	private boolean	m_DeleteOld = false;
	
	private String m_InvDocno = "";
	
	/**
	 *  Prepare - e.g., get Parameters.
	 */
	protected void prepare()
	{
		ProcessInfoParameter[] para = getParameter();
		for (int i = 0; i < para.length; i++)
		{
			String name = para[i].getParameterName();
			if (para[i].getParameter() == null)
				;
			else if (name.equals("InvDocno"))
				m_InvDocno = ((String)para[i].getParameter()).toString();
				
			else
				log.info("prepare - Unknown Parameter: " + name);
		}
	}	//	prepare
	
	/**
	 * 	Create Depreciation Workfile
	 */
	protected String doIt() throws java.lang.Exception
	{
		String msg="";
		m_InvDocno=m_InvDocno.strip();

			String sql="select a_asset_addition_id,a_asset_id,docstatus from a_asset_addition where a_sourcetype!='IMP' and c_invoice_id in(select c_invoice_id from c_invoice where documentno ='"+m_InvDocno+"')";
			try
			{
				
				int cnt=0;
				PreparedStatement pstmt = DB.prepareStatement (sql, get_TrxName());
				ResultSet rs = pstmt.executeQuery ();
				while (rs.next ())
				{
					cnt++;
					int a_asset_addition_id=rs.getInt("a_asset_addition_id");
					int asset_id=rs.getInt("a_asset_id");
					String docstatus=rs.getString("docstatus");
					
					if(docstatus.equals("DR"))
					{
						MAssetAddition asst=new MAssetAddition(getCtx(),a_asset_addition_id,get_TrxName());

						asst.setDocAction(asst.DOCACTION_Complete);
						boolean isProcessed=false;
						isProcessed=asst.processIt(asst.DOCACTION_Complete);
						if(isProcessed)
						{
							asst.save();
							msg="Forecast created for "+cnt+" assets";
						}
						else
						{
							msg="Addition not completed";
						}
					}
					else if(docstatus.equals("CO"))
					{
						int delete = DB.executeUpdate("DELETE FROM A_Depreciation_Exp WHERE processed='N' and A_Asset_ID="+asset_id+"", get_TrxName());
	
						String sqlAddition="select A_Asset_Addition_id from A_Asset_Addition where A_Asset_ID="+asset_id+"";
						int addition_id=DB.getSQLValue(get_TrxName(), sqlAddition);
						MAssetAddition addition=new MAssetAddition(getCtx(), addition_id, get_TrxName());
						
						MAsset asst=new MAsset(getCtx(), asset_id, get_TrxName());
						asst.setAssetServiceDate(addition.getDateAcct());
						asst.setIsDepreciated(true);
						asst.setAssetActivationDate(addition.getDateAcct());
						asst.setA_Asset_Status("AC");
						asst.save();
	
						
						String sql1="select coalesce(A_Depreciation_Workfile_id,0) from A_Depreciation_Workfile where A_Asset_ID="+asset_id+"";
						int workfile_id=DB.getSQLValue(get_TrxName(), sql1);
						if(workfile_id>0)
						{
							MDepreciationWorkfile wk = new MDepreciationWorkfile(getCtx(), workfile_id, get_TrxName());
							System.out.println(" forecast creating for asset_id:"+asset_id);
							wk.setA_Asset_Cost(addition.getAssetAmtEntered());
							wk.setA_Salvage_Value(new BigDecimal(1));
							wk.save();
							wk.buildDepreciation();
							msg="Forecast created for "+cnt+" assets";
						}
					}
				}	
				rs.close ();
				pstmt.close ();
				
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, "", e);
			}
		
	return msg;
			
	}
}	//	BuildDepForecastFile