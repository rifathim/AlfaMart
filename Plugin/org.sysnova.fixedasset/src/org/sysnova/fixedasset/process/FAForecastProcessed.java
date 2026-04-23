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
import java.sql.Timestamp;
import org.compiere.process.ProcessInfoParameter;
import org.compiere.process.SvrProcess;
import org.compiere.util.DB;

/**
 *	Processed the Forecast to specific period
 *	
 *  @author shyamal@sysnova.com
 *  
 */

public class FAForecastProcessed extends SvrProcess
{

	private int m_A_Asset_ID = 0;
	private int m_A_Asset_Group_ID = 0;
	private Timestamp p_DateTo=null;
	private int p_AD_Org_ID=0;
	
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
			else if (name.equals("AD_Org_ID"))
				p_AD_Org_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("A_Asset_Group_ID"))
				m_A_Asset_Group_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("A_Asset_ID"))
				m_A_Asset_ID = ((BigDecimal)para[i].getParameter()).intValue();
			else if (name.equals("DateTo"))
				p_DateTo = (Timestamp)para[i].getParameter();
			else
				log.info("prepare - Unknown Parameter: " + name);
		}
	}	//	prepare
	
	protected String doIt() throws java.lang.Exception
	{
		String msg="Completed";
		if(m_A_Asset_Group_ID<=0 && m_A_Asset_ID<=0)
		{
			return msg="select asset group or asset at least one";
		}

		else if(m_A_Asset_Group_ID>0 || m_A_Asset_ID>0)
		{
			String asset="";
			if(m_A_Asset_Group_ID>0 && m_A_Asset_ID>0)
			{
				asset="A_Asset_ID ="+m_A_Asset_ID;			
			}
			if(m_A_Asset_Group_ID>0 && m_A_Asset_ID==0)
			{
				asset="a_asset_id in(select a_asset_id from a_asset where a_asset_group_id='"+m_A_Asset_Group_ID+"')";
			}
			if(m_A_Asset_Group_ID==0 && m_A_Asset_ID>0)
			{
				asset="A_Asset_ID ="+m_A_Asset_ID;
			}
			String sql="Update A_Depreciation_Exp set processed='Y' WHERE ad_org_id="+p_AD_Org_ID+" and dateacct<='"+p_DateTo+"' and "+asset+"";
			DB.executeUpdate(sql, get_TrxName());
		}
		else
			msg="Forecast not found";
	return msg;
			
	}
}	//	BuildDepForecastFile