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

/***********************************************************************
 * 																		*
 * @work- This form to select product from attribute set instance wise  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 18 , 2022									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.webui.component.Checkbox;
import org.adempiere.webui.component.ConfirmPanel;
import org.adempiere.webui.component.Grid;
import org.adempiere.webui.component.Label;
import org.adempiere.webui.component.ListItem;
import org.adempiere.webui.component.Listbox;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.component.Row;
import org.adempiere.webui.component.Rows;
import org.adempiere.webui.component.Textbox;
import org.adempiere.webui.component.Window;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.general.model.MInvoiceExt;
import org.sysnova.general.model.MInvoiceLineExt;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.sysnova.model.X_T_TDS;
import org.sysnova.model.X_T_TDSSlab;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;

import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.webui.apps.AEnv;

public class WInvWiseTAXVATDeduction extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WInvWiseTAXVATDeduction.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	//Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WProductAttributeList";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	Trx trx = null;
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	//Panel totalPanel = new Panel();
	
	Grid grpAssetPanelLayout = new Grid();
	private Groupbox grpAssetPanel = new Groupbox();		
	Panel assetPanel = new Panel();
	Rows assetRows = grpAssetPanelLayout.newRows();
	Row assetRow=null;
	Row assetColRow=null;
	
	private ArrayList assetList = new ArrayList();
	private ArrayList assetQtyList = new ArrayList();
	
	//=====Schedule Info========
	private Label orgLabel = new Label();
	private Label orgField = new Label();

	//private WEditor orgField;
	
	private Label taxChargeLabel = new Label("TAX Service Product"); //Charge
	private Listbox taxChargeField = new Listbox();
	
	private Label vatChargeLabel = new Label("VAT Service Product"); //Charge
	private Listbox vatChargeField = new Listbox();

	private Label bpartnerLabel = new Label("Customer");
	private Label bpartnerField = new Label();
	
	private Label billCheckLabel = new Label("Bill Check No");
	private Label billCheckField = new Label("");

	private Label deductedTaxAmtLabel = new Label("Deducted TAX Amount (Manual)");
	private WNumberEditor deductedTaxAmtField = new WNumberEditor("deductedTaxAmtField", false, false, true, DisplayType.Amount, "");
	
	private Label deductedVatAmtLabel = new Label("Deducted VAT Amount (Manual)");
	private WNumberEditor deductedVatAmtField = new WNumberEditor("deductedVatAmtField", false, false, true, DisplayType.Amount, "");
	
	int T_BillChecking_ID=0;
	int tax_Prod_ID=0;
	int vat_Prod_ID=0;

	int section_ID=0;
	String sectionName="";
	int C_Invoice_ID=0;
	int C_InvoiceLine_ID=0;
	
	int AD_Org_ID=0;
	int C_BPartner_ID=0;
	BigDecimal actualPayAmt=Env.ZERO;
	
	int statusID=0; 
	boolean isSave=false; 
	String versionNo="";

	String sa;
	Textbox amnt=new Textbox();
	BigDecimal total=Env.ZERO;
	BigDecimal t=Env.ZERO;
	BigDecimal gt=Env.ZERO;
	//Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.00");
	
	HashMap hm=new HashMap();
	int M_Product_ID=0;
	BigDecimal reqQty=Env.ZERO;
	int M_Warehouse_ID=0;
	int M_Locator_ID=0;
	int C_Order_ID=0;
	private int	m_WindowNo;
	ArrayList prevlineMap = new ArrayList();
	ArrayList billInvList = new ArrayList();
	

	int C_OrderLine_ID=0;
	String prodOwner="";
	
	int M_PriceList_ID=0;
	int M_Product_Category_ID=0;

	//==================================
	private ArrayList shipQtyList = new ArrayList();
	private ArrayList pTypeList = new ArrayList();
	private ArrayList remarkList = new ArrayList();
	private ArrayList ordrAvlList = new ArrayList();

	//===========For Test
	private final String URL = "jdbc:postgresql://172.16.253.241:5454/kfg_05mar2022"; 
	private final String db_user = "adempiere"; 
	private final String db_password = "adempiere";
	
	
	//===========For Live
	/*private final String URL = "jdbc:postgresql://172.16.253.10:5432/golocdb"; 
	private final String db_user = "appuser1"; 
	private final String db_password = "kfg@app@2022";*/
	
	//==========Salesorder Info================
	
	int salesOrdertmp=0;
	int userID = 0;
	String bpValue="";
	String orderdate=null;
	String ProductType="";
	BigDecimal grandtotal=Env.ZERO;
	int bp_ID=0;
	int activity_ID=0;
	int warehouse_ID=0;
	int org_ID=0;
	String isConfirmed="";
	String PriceListType="";

	KeyNamePair[] rulesFieldKeyNamePair = null;
	HashMap invCorrAmtMap = new HashMap();

	/////////////////////////////////////////////////////////////
	
	public WInvWiseTAXVATDeduction()
	{
	}

	public WInvWiseTAXVATDeduction(int window_no,int billCheck_ID,ArrayList lMap,ArrayList bill_invList,HashMap invCorrMap)
	{
		m_WindowNo=window_no;
		T_BillChecking_ID=billCheck_ID;
		prevlineMap=lMap;
		billInvList=bill_invList;
		invCorrAmtMap=invCorrMap;
		initForm();
		this.setHeight("90%");
		this.setWidth("98%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	
	protected void initForm()
	{
		log.info("");
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try
		{
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
			 confirmPanel.addActionListener(Events.ON_CLICK, this);

			 int StatusID =getStatusID();

			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 
			 rulesFieldKeyNamePair = getTaxSection();
			 
			 
			ArrayList invLineList=getAllInvoiceLine(billInvList);
			 for(int j=0;j<invLineList.size() ;j++)
			 {
				int C_InvoiceLine_ID = (Integer)invLineList.get(j);

		    	 addOrderLineDetail(j+1,C_InvoiceLine_ID);

			}
			 
			 if(tax_Prod_ID > 0) {
				 MProduct tp=new MProduct(Env.getCtx(),tax_Prod_ID,null);
				 String tp_name=tp.getValue()+"-"+tp.getName();
				 taxChargeField.setValue(tp_name);
			 }
			
			 if(vat_Prod_ID > 0) {
				 MProduct vp=new MProduct(Env.getCtx(),vat_Prod_ID,null);
				 String vp_name=vp.getValue()+"-"+vp.getName();
				 vatChargeField.setValue(vp_name);
			 }

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getAllInvoiceLine (ArrayList invList) {
		ArrayList tax_list=new ArrayList();
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int bp_acc_ID=0;
		
		String inv_no="";
		for(int i=0;i<invList.size();i++) {
			int inv_ID=(Integer)invList.get(i);
			if(inv_no != "" || !inv_no.equals("")) {
				inv_no=inv_no+","+inv_ID;
			}
			else {
				inv_no=""+inv_ID;
			}
		}
		
		String sql = " Select C_InvoiceLine_ID "
				+ " from C_InvoiceLine "
				+ " where isActive='Y' and C_Invoice_ID in ("+inv_no+")";
		try {
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			while (rs.next()) {				
				tax_list.add(rs.getInt(1));
			}

		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		
		return tax_list;
	}
	
	
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
					
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Sales Office"); //17 June 09

		Rows rows = null;
		Row row1 = null;
		
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");
		grpSelectionPanel.setVisible(true);
		
		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");

	    MBillChecking blchk=new MBillChecking(Env.getCtx(),T_BillChecking_ID,null);

		row1.appendCellChild(billCheckLabel,2);
		billCheckLabel.setStyle("font-weight:bold");
		row1.appendCellChild(billCheckField,1);
		billCheckField.setValue(""+blchk.getDocumentNo());		
		
		MBPartner bp= new MBPartner(Env.getCtx(),blchk.getC_BPartner_ID(),null);
		row1.appendCellChild(bpartnerLabel,1);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,3);
		bpartnerField.setValue(""+bp.getValue()+"-"+bp.getName());	

		row1.appendCellChild(taxChargeLabel,2);
		taxChargeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(taxChargeField,4);
		taxChargeField.addActionListener(this);
		taxChargeField.setWidth("98%");
		
		KeyNamePair[] taxChargeFieldKeyNamePair = getTaxCharge();
		taxChargeField.setRows(1);
		taxChargeField.setMold("select");
		
		for (int i = 0; i < taxChargeFieldKeyNamePair.length; i++)
		{
			taxChargeField.appendItem(taxChargeFieldKeyNamePair[i].getName(), taxChargeFieldKeyNamePair[i]);
			if(i==1 && taxChargeFieldKeyNamePair.length == 2) {
				taxChargeField.setSelectedIndex(i);
				tax_Prod_ID=taxChargeFieldKeyNamePair[i].getKey();
			}
		}


		row1.appendCellChild(vatChargeLabel,2);
		vatChargeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(vatChargeField,4);
		vatChargeField.addActionListener(this);
		vatChargeField.setWidth("98%");
		
		KeyNamePair[] vatChargeFieldKeyNamePair = getVATCharge();
		vatChargeField.setRows(1);
		vatChargeField.setMold("select");
		
		for (int i = 0; i < vatChargeFieldKeyNamePair.length; i++)
		{
			vatChargeField.appendItem(vatChargeFieldKeyNamePair[i].getName(), vatChargeFieldKeyNamePair[i]);
			if(i==1 && vatChargeFieldKeyNamePair.length == 2) {
				vatChargeField.setSelectedIndex(i);
				vat_Prod_ID=vatChargeFieldKeyNamePair[i].getKey();
			}
		}
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private KeyNamePair[] getTaxCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";

			sql = " Select M_Product_ID,value||'-'||name as pname from M_Product where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by pname "; //like '%"+name.toLowerCase()+"%'
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getVATCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = " Select M_Product_ID,value||'-'||name as pname from M_Product where isActive='Y' and"
					+ "  name = 'Withholding VAT Payable-Vendors' \n" 
					+" and ad_client_id="+AD_Client_ID+" order by pname "; //like '%"+name.toLowerCase()+"%'
		
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	private KeyNamePair[] getTaxSection()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select " // distinct row_number() over (order by law),law "
				   + " T_TDS_ID,name ||'['||law||']'  as pname "
				   + " from t_tds tt  "
				   + " where isactive = 'Y' "
				   + " and AD_Client_ID="+AD_Client_ID
				   + " order by pname "
				   + " "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getInvoice()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " select " // distinct row_number() over (order by law),law "
				   + " inv.C_Invoice_ID,inv.documentno "
				   + " from T_Bill_MR blmr \n"
				   + " Join C_Invoice inv on (blmr.C_Invoice_ID = inv.C_Invoice_ID)  "
				   + " where blmr.isActive='Y' and inv.isactive = 'Y' "
				   + " and inv.AD_Client_ID="+AD_Client_ID
				   + " and blmr.T_Bill_Checking_ID = "+T_BillChecking_ID
				   + " order by documentno "
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	private KeyNamePair[] getInvoiceLine(int invoice_ID)
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		String sql = " Select  C_InvoiceLine_ID ,mp.value||'-'||mp.name||'|'||round(linenetAmt,2)  \n" + 
				"from 	C_InvoiceLine invl\n" + 
				"	Join M_Product mp on (mp.M_Product_ID = invl.M_Product_ID)\n" + 
				"where 	invl.isActive='Y' and C_Invoice_ID= "+invoice_ID
				   ;
		return DB.getKeyNamePairs(sql,true);
	}
	
	
	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	
	private void createMainPanel ()
	{
		this.getChildren().clear();

		m_selectionList.clear();
		shipQtyList.clear();
		//grpSelectionPanel.setStyle("width:98%;position:absolute; top:0%; overflow:auto");
		this.appendChild(grpSelectionPanel);
		this.setTooltiptext("www.sysnova.com");
		
		Caption c1=new Caption("VAT/TAX Service Product Selection");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("VAT/TAX Correction");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:80%;width:100%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
		this.appendChild(grptotalPanel);
		 
		confirmPanel.setStyle("height:30px; width:12.5%;top:93.5%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
		
	public void addOrderLine(){
		if(productColRow !=null)
		{
			productColRow.getChildren().clear();
		}
		
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		pTypeList.clear();
		remarkList.clear();
		ordrAvlList.clear();

		Caption title2 = new Caption("Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		Panel detailPanel = new Panel();
		detailPanel.setStyle("width:100%; overflow:auto;");
		grptotalPanel.appendChild(detailPanel);
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:75%; width:100%; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		Grid grptotalPanelLayout1 = new Grid();
		Rows productRows1 = grptotalPanelLayout1.newRows();
		Row productColRow1 =productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");
		detailPanel.appendChild(grptotalPanelLayout1);
		
		Label t1=new Label("Basic Information");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,15);
		
		t1=new Label("VDS");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,12);
		
		t1=new Label("TDS");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,16);
		
		t1=new Label("");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,5);
		
		//productColRow =productRows.newRow();
		//productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		Grid grptotalPanelLayout2 = new Grid();
		Rows productRows2 = grptotalPanelLayout2.newRows();
		Row productColRow2 =productRows2.newRow();
		productColRow2.setStyle("border-width:0.1px;background-color :#ADD8E6");
		detailPanel.appendChild(grptotalPanelLayout2);

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		//Basic Part  ==== 9
		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,1);
		
		t=new Label("Invoice");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("Invoice Line");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,3);	
		
		t=new Label("Line Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,3);
		
		t=new Label("Add/Deduct Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,3);	
		
		t=new Label("Corrected Line Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,3);	
		
		//VDS Part === 9
		t=new Label("PO Selected Rate %"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("PO Selected Supplier Status");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("System Deducted VDS Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);		
		
		t=new Label("Deduct Yes/No"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("Applicable Rate %");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("Applicable VAT");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow2.appendCellChild(t,2);
		
		t=new Label("Net VDS Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		//TDS Part  === 13
		
		t=new Label("PO Selected Rate %"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("PO Selected Rules");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("System Deducted TDS Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("Deduct Yes/No"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("Applicable Rate %");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("Applicable Rules"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,4);
		
		t=new Label("Applicable TAX");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow2.appendCellChild(t,2);
		
		t=new Label("Net TDS Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		//Common Part   === 5
		/*t=new Label("Net Payable Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);*/ //2026-02-15 stop by shanzida suggest by rifat bhaia
		
		t=new Label("Comments");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,3);

	}
	private void addOrderLineDetail (int sl,int C_InvoiceLine_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		
		Vector line=new Vector();

		String aa="";
		
		MInvoiceLineExt invl = new MInvoiceLineExt(Env.getCtx(),C_InvoiceLine_ID,null);
		MInvoiceExt inv = new MInvoiceExt(Env.getCtx(),invl.getC_Invoice_ID(),null);
		MProduct invp = new MProduct(Env.getCtx(),invl.getM_Product_ID(),null);
		X_T_TDSSlab tslb= new X_T_TDSSlab(Env.getCtx(),invl.getT_TDSSlab_ID(),null);
		X_T_TDS ts= new X_T_TDS(Env.getCtx(),tslb.getT_TDS_ID(),null);
		BigDecimal d_totalCorrAmt=Env.ZERO;
		
		if(invCorrAmtMap.containsKey(invl.getC_Invoice_ID())) { 
			ArrayList invCorrList=(ArrayList)invCorrAmtMap.get(invl.getC_Invoice_ID());
			for(int i=0;i<invCorrList.size();i++) {
				Vector line1=(Vector)invCorrList.get(i);
				int p_C_InvoiceLine_ID = (Integer)line1.get(0);
				int p_add_prodID = (Integer)line1.get(1);
	        	BigDecimal p_addAmt = (BigDecimal)line1.get(2);
				int p_deduct_prodID = (Integer)line1.get(3);
	        	BigDecimal p_deductAmt = (BigDecimal)line1.get(4);
	        	BigDecimal p_net_amt = (BigDecimal)line1.get(5);
				int p_T_BillTax_ID = (Integer)line1.get(6);
				
				if(p_C_InvoiceLine_ID == C_InvoiceLine_ID) {
					d_totalCorrAmt=p_addAmt.subtract(p_deductAmt);
					break;
				}
				
			}
		}

		//Basic Part  == 9
		
        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
        Label invDocLabel=new Label(inv.getDocumentNo());
        productColRow.appendCellChild(invDocLabel.rightAlign(),2);
        invDocLabel.setTooltiptext(inv.getDocumentNo());
        productColRow.appendCellChild(new Label(invl.getLine()+"_"+invp.getValue()+"-"+invp.getName()),3);
        productColRow.appendCellChild(new Label(""+invl.getLineNetAmt().setScale(2,BigDecimal.ROUND_HALF_UP)),3);
        productColRow.appendCellChild(new Label(""+d_totalCorrAmt.setScale(2,BigDecimal.ROUND_HALF_UP)),3);
        productColRow.appendCellChild(new Label(""+(invl.getLineNetAmt().add(d_totalCorrAmt)).setScale(2,BigDecimal.ROUND_HALF_UP)),3);

        //===VDS Part == 9
        
        productColRow.appendCellChild(new Label(""+invl.getVATRate()),2);
        if(inv.getSupplier_Status() != null && !inv.getSupplier_Status().equals(""))
        	productColRow.appendCellChild(new Label(""+inv.getSupplier_Status()),2);
        else
        	productColRow.appendCellChild(new Label(""),2);       

        productColRow.appendCellChild(new Label(""+invl.getVatAmt().negate().setScale(2,BigDecimal.ROUND_HALF_UP)),2);

        Checkbox vcb = new Checkbox();
    	vcb.setSelected(false);
		vcb.setEnabled(true);
		vcb.addActionListener(this);	
        productColRow.appendCellChild(vcb,2);    
        
        WNumberEditor vatRateField = new WNumberEditor("vatRateField", false, false, true, DisplayType.Amount, "");
        vatRateField.addValueChangeListener(this);
        productColRow.appendCellChild(vatRateField.getComponent(),2);   
        vatRateField.setReadWrite(false);

        Label add_vdsLabel=new Label("");
       // productColRow.appendCellChild(add_vdsLabel,2);
        
        Label net_vdsLabel=new Label("");
        productColRow.appendCellChild(net_vdsLabel,2);

        
        //===TDS Part   == 13
        productColRow.appendCellChild(new Label(""+tslb.getRate()),2);
        //productColRow.appendCellChild(new Label(""+ts.getName()),2);
        productColRow.appendCellChild(new Label(ts.getName() != null ? ts.getName() : ""),2); //added shanzida

        productColRow.appendCellChild(new Label(""+invl.getTaxAmt().negate().setScale(2,BigDecimal.ROUND_HALF_UP)),2);

        Checkbox tcb = new Checkbox();
    	tcb.setSelected(false);
		tcb.setEnabled(true);
		tcb.addActionListener(this);	
        productColRow.appendCellChild(tcb,2);    

        WNumberEditor tdsRateField = new WNumberEditor("tdsRateField", false, false, true, DisplayType.Amount, "");
        tdsRateField.addValueChangeListener(this);
        productColRow.appendCellChild(tdsRateField.getComponent(),2);    
        tdsRateField.setReadWrite(false);

       // Label net_tdsLabel1=new Label("");
       // productColRow.appendCellChild(net_tdsLabel1,4);   
        
    	Listbox rulesField = new Listbox();	
		productColRow.appendCellChild(rulesField,4);
		rulesField.addActionListener(this);
		rulesField.setWidth("98%");
		
		rulesField.setRows(1);
		rulesField.setMold("select");
		
		for (int i = 0; i < rulesFieldKeyNamePair.length; i++)
		{
			rulesField.appendItem(rulesFieldKeyNamePair[i].getName(), rulesFieldKeyNamePair[i]);
		}  
		
        Label add_tdsLabel=new Label("");
       // productColRow.appendCellChild(add_tdsLabel,2);
        
        Label net_tdsLabel=new Label("");
        productColRow.appendCellChild(net_tdsLabel,2);   
                
        //Common ==5
        
        /*Label net_amt=new Label("");
        productColRow.appendCellChild(net_amt,2);   */
        
        Label comment=new Label("");
        productColRow.appendCellChild(comment,3);   
        
        int p_T_BillTax_ID=0;
        
        for(int j=0;j<prevlineMap.size() ;j++){  
			Vector line1=(Vector)prevlineMap.get(j);
			int p_C_InvoiceLine_ID = (Integer)line1.get(0);
			boolean vcbIsChecked = (boolean)line1.get(1);
        	BigDecimal p_vatRate = (BigDecimal)line1.get(2);
        	BigDecimal p_vatAmt = (BigDecimal)line1.get(3);
			boolean tcbIsChecked = (boolean)line1.get(4);
        	BigDecimal p_taxRate = (BigDecimal)line1.get(5);
        	BigDecimal p_taxAmt = (BigDecimal)line1.get(6);
			int p_T_TDS_ID = (Integer)line1.get(7);
			p_T_BillTax_ID = (Integer)line1.get(8);
			
			int vatProd_ID = (Integer)line1.get(9);
			int taxProd_ID = (Integer)line1.get(10);
			
			if(vatProd_ID > 0) vat_Prod_ID=vatProd_ID;
			if(taxProd_ID > 0) tax_Prod_ID=taxProd_ID;


        	if(p_C_InvoiceLine_ID == C_InvoiceLine_ID)
        	{
        		vcb.setChecked(vcbIsChecked);
        		vatRateField.setValue(p_vatRate);
        		vatRateField.setReadWrite(vcbIsChecked);
        		net_vdsLabel.setValue(""+p_vatAmt);
        		
        		tcb.setChecked(tcbIsChecked);
        		tdsRateField.setValue(p_taxRate);
        		tdsRateField.setReadWrite(tcbIsChecked);
        		net_tdsLabel.setValue(""+p_taxAmt);
        		
        		if(p_T_TDS_ID > 0) {
        			X_T_TDS tds=new X_T_TDS(Env.getCtx(),p_T_TDS_ID,null);
        			String tds_value=tds.getName()+"["+tds.getLaw()+"]";
        			rulesField.setValue(tds_value);
        		}
        		
        		
        	}
        	//shanzida 2026-02-15
        	else {

        	    MInvoiceLineExt invl1 = new MInvoiceLineExt(Env.getCtx(), C_InvoiceLine_ID, null);
        	    MInvoice inv1 = new MInvoice(Env.getCtx(), invl1.getC_Invoice_ID(), null);

        	    BigDecimal lineAmt = invl1.getLineNetAmt();

        	    BigDecimal vatRate = vatRateField.getValue() != null
        	            ? (BigDecimal) vatRateField.getValue()
        	            : Env.ZERO;

        	    BigDecimal vatAmt = invl1.getVatAmt().negate();
        	    BigDecimal totalVDS = Env.ZERO;
        	    if (vatRate==Env.ZERO) {
        	    	totalVDS = lineAmt;
        	    }
        	    else {
        	     totalVDS = lineAmt.divide(Env.ONEHUNDRED.add(vatRate), inv1.getPrecision(), BigDecimal.ROUND_HALF_UP)
        	            .multiply(vatRate);}

        	    BigDecimal net_vds = totalVDS.subtract(vatAmt);

        	    net_vdsLabel.setValue("" + net_vds.setScale(2, BigDecimal.ROUND_HALF_UP));

        	    BigDecimal taxAmt = invl1.getTaxAmt().negate();

        	    BigDecimal tdsRate = tdsRateField.getValue() != null ? (BigDecimal) tdsRateField.getValue(): Env.ZERO;

        	    BigDecimal baseAmt = lineAmt.divide(Env.ONEHUNDRED.add(vatRate), inv1.getPrecision(), BigDecimal.ROUND_HALF_UP).multiply(Env.ONEHUNDRED);
        	    BigDecimal totalTDS=Env.ZERO;
        	    if (tdsRate==Env.ZERO) {
        	    	totalTDS = baseAmt;
        	    }else
        	     totalTDS = baseAmt.multiply(tdsRate.divide(Env.ONEHUNDRED, inv1.getPrecision(), BigDecimal.ROUND_HALF_UP));

        	    BigDecimal net_tds = totalTDS.subtract(taxAmt);

        	    net_tdsLabel.setValue("" + net_tds.setScale(2, BigDecimal.ROUND_HALF_UP));
        	}
        }
       if(prevlineMap.size()<=0) {
			MBillChecking billCheck=new MBillChecking(Env.getCtx(),T_BillChecking_ID,null);
			 if(billCheck.getvatProd_ID() > 0) vat_Prod_ID=billCheck.getvatProd_ID();
			 if(billCheck.gettaxProd_ID() > 0) tax_Prod_ID=billCheck.gettaxProd_ID();

			 

			 /*BigDecimal lineAmt=invl.getLineNetAmt().add(d_totalCorrAmt);

			 if(d_totalCorrAmt.compareTo(Env.ZERO) != 0) {
				BigDecimal vatAmt=invl.getVatAmt().negate();
				
				
					BigDecimal totalVDS=(lineAmt.divide((Env.ONEHUNDRED.add(new BigDecimal(invl.getVATRate()))), inv.getPrecision(), BigDecimal.ROUND_HALF_UP)).multiply(new BigDecimal(invl.getVATRate()));						
					BigDecimal net_vds=totalVDS.subtract(vatAmt);
					
					if(invl.getVatAmt().compareTo(Env.ZERO)!= 0 && net_vds.compareTo(Env.ZERO) != 0) {
						vcb.setChecked(true);
		        		vatRateField.setValue(""+invl.getVATRate());
		        		vatRateField.setReadWrite(true);
		        		net_vdsLabel.setValue(""+net_vds);
					}
					
					BigDecimal taxAmt=invl.getTaxAmt().negate();
					BigDecimal baseAmt=(lineAmt.divide((Env.ONEHUNDRED.add(new BigDecimal(invl.getVATRate()))), inv.getPrecision(), BigDecimal.ROUND_HALF_UP)).multiply(Env.ONEHUNDRED);					
					BigDecimal totalTDS =baseAmt.multiply(tslb.getRate().divide(Env.ONEHUNDRED, inv.getPrecision(), BigDecimal.ROUND_HALF_UP));

					BigDecimal net_tds=totalTDS.subtract(taxAmt);
					//net_tdsLabel.setValue(""+net_tds);
					if(net_vds.compareTo(Env.ZERO) != 0) {
						tcb.setChecked(true);
		        		tdsRateField.setValue(""+tslb.getRate());
		        		tdsRateField.setReadWrite(true);
		        		net_tdsLabel.setValue(""+net_tds);
					}
				//}
			}*/
			 
		}
	
		line.add(C_InvoiceLine_ID);
		line.add(vcb);
		line.add(vatRateField);
		line.add(net_vdsLabel);
		line.add(tcb);
		line.add(tdsRateField);
		line.add(rulesField);
		line.add(net_tdsLabel);
		line.add(p_T_BillTax_ID);
		line.add(d_totalCorrAmt);

		invList.add(line);

	}	//	addDisplay


	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	HashMap lineMap=new HashMap();
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source == taxChargeField)
		{
			tax_Prod_ID=0;
			ListItem listitemproduct = taxChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				tax_Prod_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == vatChargeField)
		{
			vat_Prod_ID=0;
			ListItem listitemproduct = vatChargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				vat_Prod_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		
		else if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			//	need to de-select the others in group	
			
			////////////////////////////////my enable okk
			enableOK();
			
		}	//	JCheckBox or JRadioButton

		
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
			//SessionManager.getAppDesktop().closeActiveWindow();
		}
			
	}
	String contractNo="";
	String docstatus="";
	int c_bpartner_ID=0;
	Date datestart=null;
	Date datefinish=null;
	int c_Order_ID=0;
	String approved="";

	//	actionPerformed

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		//	Enable OK
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
	}
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
    ArrayList dataList=new ArrayList();

	private void payment_isCheck(){

		dataList.clear();
		
		if(vat_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, this, "Error","Please Enter VAT Service Product.");
			return;
		}
		
		if(tax_Prod_ID <= 0) {
			FDialog.error(m_WindowNo, this, "Error","Please Enter TAX Service Product.");
			return;
		}
		
		for(int i=0;i<invList.size();i++) {
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			Checkbox vcb = (Checkbox)line.get(1);
			WNumberEditor vatRateField = (WNumberEditor)line.get(2);
			Label net_vdsLabel = (Label)line.get(3);
			Checkbox tcb = (Checkbox)line.get(4);
			WNumberEditor tdsRateField = (WNumberEditor)line.get(5);
			Listbox rulesField = (Listbox)line.get(6);
			Label net_tdsLabel = (Label)line.get(7);
			int T_BillTax_ID=  (Integer)line.get(8);
			BigDecimal correction_Amount=  (BigDecimal)line.get(9);
			
			MInvoiceLineExt invl= new MInvoiceLineExt(Env.getCtx(),invoiceLine_ID,null);

			int T_TDS_ID=0;
			ListItem listRulesField = rulesField.getSelectedItem();
			Object rulesFieldvalue =null;
			KeyNamePair rulesFieldKeyNamePair = null;
			if (listRulesField != null)
			{
				rulesFieldKeyNamePair = (KeyNamePair)listRulesField.getValue();
				rulesFieldvalue= rulesFieldKeyNamePair.getKey();
				T_TDS_ID=Integer.valueOf( rulesFieldvalue+"").intValue();
			}
						
			/*if(!vcb.isChecked() && !tcb.isChecked()) {
				FDialog.error(m_WindowNo, this, "Error","One must be given Deducted VAT Amount must be a positive value.");
				return;
			}*/

			BigDecimal taxAmt = Env.ZERO;
			BigDecimal vatAmt = Env.ZERO;
			
			BigDecimal taxRate = Env.ZERO;
			BigDecimal vatRate = Env.ZERO;
						
			if(vatRateField.getValue() != null) {
				vatRate=(BigDecimal)vatRateField.getValue();
			}
			if(net_vdsLabel.getValue() != null && !net_vdsLabel.getValue().equals("")) {
				vatAmt=new BigDecimal(net_vdsLabel.getValue());
			}
			if(vcb.isChecked() && vatAmt.compareTo(Env.ZERO) == 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted VAT Amount can not be ZERO.");
				return;
			}	
			
			if(vcb.isChecked() && invl.getTaxAmt().compareTo(Env.ZERO)!= 0 && !tcb.isChecked()) {
				FDialog.error(m_WindowNo, this, "Error","TDS Deduct must be selected as VDS is corrected and TAX amount exists for invoice line. SL :"+(i+1));
				return;
			}
			
			if(tdsRateField.getValue() != null) {
				taxRate=(BigDecimal)tdsRateField.getValue();
			}
			if(net_tdsLabel.getValue() != null && !net_tdsLabel.getValue().equals("")) {
				taxAmt=new BigDecimal(net_tdsLabel.getValue());
			}
			if(tcb.isChecked() && taxAmt.compareTo(Env.ZERO) == 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted TAX Amount can not be ZERO.");
				return;
			}	
			
			BigDecimal d_totalCorrAmt=Env.ZERO;
			if(invCorrAmtMap.containsKey(invl.getC_Invoice_ID())) {
				ArrayList invCorrList=(ArrayList)invCorrAmtMap.get(invl.getC_Invoice_ID());
				for(int j=0;j<invCorrList.size();j++) {
					Vector line1=(Vector)invCorrList.get(j);
					int p_C_InvoiceLine_ID = (Integer)line1.get(0);
					int p_add_prodID = (Integer)line1.get(1);
		        	BigDecimal p_addAmt = (BigDecimal)line1.get(2);
					int p_deduct_prodID = (Integer)line1.get(3);
		        	BigDecimal p_deductAmt = (BigDecimal)line1.get(4);
		        	BigDecimal p_net_amt = (BigDecimal)line1.get(5);
					int p_T_BillTax_ID = (Integer)line1.get(6);
					
					if(p_C_InvoiceLine_ID == invoiceLine_ID) {
						d_totalCorrAmt=p_addAmt.subtract(p_deductAmt);
						break;
					}					
				}								
			}
			
			if(d_totalCorrAmt.compareTo(Env.ZERO) != 0) {
					BigDecimal inv_vatAmt=invl.getVatAmt().negate();

					
					if(invl.getVatAmt().compareTo(Env.ZERO)!= 0 && !vcb.isChecked()) {
						FDialog.error(m_WindowNo, this, "Error","VDS Deduct must be selected as value is corrected and VAT amount exists for invoice line. SL :"+(i+1));
						return;
					}
					
					if(invl.getTaxAmt().compareTo(Env.ZERO)!= 0 && !tcb.isChecked()) {
						FDialog.error(m_WindowNo, this, "Error","TDS Deduct must be selected as value is corrected and TAX amount exists for invoice line. SL :"+(i+1));
						return;
					}
			}
		}
		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			Checkbox vcb = (Checkbox)line.get(1);
			WNumberEditor vatRateField = (WNumberEditor)line.get(2);
			Label net_vdsLabel = (Label)line.get(3);
			Checkbox tcb = (Checkbox)line.get(4);
			WNumberEditor tdsRateField = (WNumberEditor)line.get(5);
			Listbox rulesField = (Listbox)line.get(6);
			Label net_tdsLabel = (Label)line.get(7);
			int T_BillTax_ID=  (Integer)line.get(8);
			BigDecimal correction_Amount=  (BigDecimal)line.get(9);

			BigDecimal taxAmt = Env.ZERO;
			BigDecimal vatAmt = Env.ZERO;
			
			BigDecimal taxRate = Env.ZERO;
			BigDecimal vatRate = Env.ZERO;
						
			if(vatRateField.getValue() != null) {
				vatRate=(BigDecimal)vatRateField.getValue();
			}
			if(net_vdsLabel.getValue() != null && !net_vdsLabel.getValue().equals("")) {
				vatAmt=new BigDecimal(net_vdsLabel.getValue());
			}
			
			if(tdsRateField.getValue() != null) {
				taxRate=(BigDecimal)tdsRateField.getValue();
			}
			if(net_tdsLabel.getValue() != null && !net_tdsLabel.getValue().equals("")) {
				taxAmt=new BigDecimal(net_tdsLabel.getValue());
			}
			
			int T_TDS_ID=0;
			ListItem listRulesField = rulesField.getSelectedItem();
			Object rulesFieldvalue =null;
			KeyNamePair rulesFieldKeyNamePair = null;
			if (listRulesField != null)
			{
				rulesFieldKeyNamePair = (KeyNamePair)listRulesField.getValue();
				rulesFieldvalue= rulesFieldKeyNamePair.getKey();
				T_TDS_ID=Integer.valueOf( rulesFieldvalue+"").intValue();
			}

	        boolean isPrevMapExist=false;
	        
        	if(prevlineMap != null && prevlineMap.size() > 0){
				for(int j=0;j<prevlineMap.size() ;j++){  
					Vector line1=(Vector)prevlineMap.get(j);
					int p_C_InvoiceLine_ID = (Integer)line1.get(0);
					boolean vcbIsChecked = (boolean)line1.get(1);
		        	BigDecimal p_vatRate = (BigDecimal)line1.get(2);
		        	BigDecimal p_vatAmt = (BigDecimal)line1.get(3);
					boolean tcbIsChecked = (boolean)line1.get(4);
		        	BigDecimal p_taxRate = (BigDecimal)line1.get(5);
		        	BigDecimal p_taxAmt = (BigDecimal)line1.get(6);
					int p_T_TDS_ID = (Integer)line1.get(7);

		        	if(p_C_InvoiceLine_ID == invoiceLine_ID)
		        	{
		        		line1.set(1,vcb.isChecked());
		        		line1.set(2,vatRate);
		        		line1.set(3,vatAmt);
		        		line1.set(4,tcb.isChecked());
		        		line1.set(5,taxRate);
		        		line1.set(6,taxAmt);
		        		line1.set(7,T_TDS_ID);
		        		line1.set(9,vat_Prod_ID);
		        		line1.set(10,tax_Prod_ID);
		        		line1.set(11, correction_Amount);
		        		isPrevMapExist=true;
		        	}
		        	
				}
				
				if(isPrevMapExist == false) {
	        		Vector line2=new Vector();
		        	line2.add(invoiceLine_ID);
		        	line2.add(vcb.isChecked());
		        	line2.add(vatRate);
		        	line2.add(vatAmt);
		        	line2.add(tcb.isChecked());
		        	line2.add(taxRate);
		        	line2.add(taxAmt);
		        	line2.add(T_TDS_ID);
		        	line2.add(T_BillTax_ID);
		        	line2.add(vat_Prod_ID);
		        	line2.add(tax_Prod_ID);
	        		line2.add(correction_Amount);

		        	prevlineMap.add(line2);
	        		
	        	}
			}
        	else{
        		if(taxAmt.compareTo(Env.ZERO) != 0 || vatAmt.compareTo(Env.ZERO) != 0 ){
		        	Vector line2=new Vector();
		        	line2.add(invoiceLine_ID);
		        	line2.add(vcb.isChecked());
		        	line2.add(vatRate);
		        	line2.add(vatAmt);
		        	line2.add(tcb.isChecked());
		        	line2.add(taxRate);
		        	line2.add(taxAmt);
		        	line2.add(T_TDS_ID);
		        	line2.add(T_BillTax_ID);
		        	line2.add(vat_Prod_ID);
		        	line2.add(tax_Prod_ID);
	        		line2.add(correction_Amount);

		        	dataList.add(line2);
        		}
        		else {
        			if(i==0) {
	        			Vector line2=new Vector();
			        	line2.add(0);
			        	line2.add(vcb.isChecked());
			        	line2.add(vatRate);
			        	line2.add(vatAmt);
			        	line2.add(tcb.isChecked());
			        	line2.add(taxRate);
			        	line2.add(taxAmt);
			        	line2.add(T_TDS_ID);
			        	line2.add(T_BillTax_ID);
			        	line2.add(vat_Prod_ID);
			        	line2.add(tax_Prod_ID);
		        		line2.add(correction_Amount);

			        	dataList.add(line2);
        			}
        		}
        	}	        
		}
		
		dispose();
		
	}
	
	private void cmd_selection (Object source)
	{
		for(int i=0; i<invList.size(); i++) {
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			Checkbox vcb = (Checkbox)line.get(1);
			WNumberEditor vatRateField = (WNumberEditor)line.get(2);
			Label net_vdsLabel = (Label)line.get(3);
			Checkbox tcb = (Checkbox)line.get(4);
			WNumberEditor tdsRateField = (WNumberEditor)line.get(5);
			Listbox rulesField = (Listbox)line.get(6);
			Label net_tdsLabel = (Label)line.get(7);
			

			if(source == vcb) {
				if(vcb.isChecked()) {
					//tcb.setChecked(vcb.isChecked());
				}
			}
			
			if(source == tcb) {
				/*if(vcb.isChecked()) {
					tcb.setChecked(vcb.isChecked());
				}
				else 
					tcb.setChecked(tcb.isChecked());*/				
			}
			
			vatRateField.setReadWrite(vcb.isChecked());
			tdsRateField.setReadWrite(tcb.isChecked());

		}
		
	}	//	cmd_selection
	
	
	/**
	 * 	Is Selection Selected
	 *	@param source CheckBox or RadioButton
	 *	@return true if selected
	 */
	
	
	private boolean isSelectionSelected (Object source)
	{
		boolean retValue = false;
		
		if (source instanceof Checkbox)
			retValue = ((Checkbox)source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio)source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);
		
		return retValue;
	}
	
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 
	 */
	
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();		
		Object source =e.getSource();
		
		if(name.equals("deductedTaxAmtField")){
			BigDecimal deductedTaxAmount = Env.ZERO;
			if(deductedTaxAmtField.getValue() != null){
				deductedTaxAmount = (BigDecimal)deductedTaxAmtField.getValue();
			}
			
			if(deductedTaxAmount.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted TAX Amount must be greater than ZERO.");
				return;
			}

			deductedTaxAmtField.setValue(null);
		}
		
		for(int i=0; i<invList.size(); i++) {
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			Checkbox vcb = (Checkbox)line.get(1);
			WNumberEditor vatRateField = (WNumberEditor)line.get(2);
			Label net_vdsLabel = (Label)line.get(3);
			Checkbox tcb = (Checkbox)line.get(4);
			WNumberEditor tdsRateField = (WNumberEditor)line.get(5);
			Listbox rulesField = (Listbox)line.get(6);
			Label net_tdsLabel = (Label)line.get(7);	
			int p_T_BillTax_ID = (Integer)line.get(8);
			BigDecimal correction_Amount=  (BigDecimal)line.get(9);

			//Label add_vdsLabel = (Label)line.get(9);	
			//Label add_tdsLabel = (Label)line.get(10);	
				
			//vatRateField.setReadWrite(vcb.isChecked());
			//tdsRateField.setReadWrite(tcb.isChecked());

			MInvoiceLineExt invl = new MInvoiceLineExt(Env.getCtx(),invoiceLine_ID,null);
			MInvoice inv = new MInvoice(Env.getCtx(),invl.getC_Invoice_ID(),null);

			BigDecimal lineAmt=invl.getLineNetAmt().add(correction_Amount);
			BigDecimal totalVDS=Env.ZERO;

			if(vcb.isChecked() && vatRateField.getValue() != null) {
				BigDecimal vatRate=(BigDecimal)vatRateField.getValue();
				BigDecimal vatAmt=invl.getVatAmt().negate();
				//if(invl.getVDSIncluding() == true) {
					totalVDS=(lineAmt.divide((Env.ONEHUNDRED.add(vatRate)), inv.getPrecision(), BigDecimal.ROUND_HALF_UP)).multiply(vatRate);
				/*}
				if(invl.getVDSexcluding() == true) {
					totalVDS=((lineAmt.divide(Env.ONEHUNDRED, inv.getPrecision(), BigDecimal.ROUND_HALF_UP)).multiply(vatRate));
				}*/
				BigDecimal net_vds=totalVDS.subtract(vatAmt);
				net_vdsLabel.setValue(""+net_vds.setScale(BigDecimal.ROUND_HALF_UP,2));
				
				//net_vdsLabel.setValue(""+totalVDS.setScale(BigDecimal.ROUND_HALF_UP,2));
			}
	        
			if(tcb.isChecked()&& tdsRateField.getValue() != null) {
				BigDecimal taxAmt=invl.getTaxAmt().negate();
				BigDecimal vatRate=new BigDecimal(invl.getVATRate());//(BigDecimal)vatRateField.getValue();
				BigDecimal baseAmt=Env.ZERO;
				BigDecimal tdsRate=(BigDecimal)tdsRateField.getValue();
				BigDecimal totalTDS=Env.ZERO;
				
				if(vcb.isChecked() && vatRateField.getValue() != null)
					vatRate=(BigDecimal)vatRateField.getValue();
				//if(invl.getVDSIncluding() == true) {
					baseAmt=(lineAmt.divide((Env.ONEHUNDRED.add(vatRate)), inv.getPrecision(), BigDecimal.ROUND_HALF_UP)).multiply(Env.ONEHUNDRED);
				/*}
				if(invl.getVDSexcluding() == true) {
					baseAmt=lineAmt;
				}*/
				totalTDS =baseAmt.multiply(tdsRate.divide(Env.ONEHUNDRED, inv.getPrecision(), BigDecimal.ROUND_HALF_UP));

				BigDecimal net_tds=totalTDS.subtract(taxAmt);
				net_tdsLabel.setValue(""+net_tds.setScale(BigDecimal.ROUND_HALF_UP,2));
				//net_tdsLabel.setValue(""+totalTDS.setScale(BigDecimal.ROUND_HALF_UP,2));

			}


		}
		

	}   //  vetoableChange
	
		
	/**************************************************************************
	 *  Lock User Interface.
	 *  Called from the Worker before processing
	 *  @param pi process info
	 */
	public void lockUI ()
	{
		Clients.showBusy("Processing...");
	}   //  lockUI

	/**
	 *  Unlock User Interface.
	 *  Called from the Worker when processing is done
	 *  @param pi result of execute ASync call
	 */
	public void unlockUI ()
	{		
		Clients.showBusy(null);
	}   //  unlockUI

	
	/**
	 *  Check if the accounting period is opened/closed
	 *  
	 */
	private String isPeriodOpen( Timestamp DateTrx ) throws Exception
	{
		String isPeriodOpen="";
		//Timestamp DateTrx = (Timestamp)invDateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_SalesOrder))
		{
			isPeriodOpen = "Error : PeriodClosed ";			
		}
		return isPeriodOpen;
	}
	private boolean isIntegerValue(BigDecimal bd) {
	    boolean ret;

	    try 
	    {
	        bd.toBigIntegerExact();
	        ret = true;
	    } 
	    catch (ArithmeticException ex) 
	    {
	        ret = false;
	    }
	    return ret;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/*
	 * @date 17 June 09
	 */
	public void setStatusID(int status_id)
	{
		statusID=status_id;
	}
	
	/**
	 * 	Set Trx
	 *	@param trxName transaction
	 */
	public void set_TrxName (String trxName)
	{
		m_trxName = trxName;
	}	//	setTrx

	/**
	 * 	Get Trx
	 *	@return transaction
	 */
	public String get_TrxName()
	{
		return m_trxName;
	}	//	getTrx
	
	public void setOrgID(int org_id)
	{
		orgID=org_id;
	}
	public ArrayList getList(){
		return dataList; //lineMap;
	}
	
}
