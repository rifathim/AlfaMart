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
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.sysnova.general.model.MInvoiceLineExt;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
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

public class WBillInvWiseValueCorrection extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBillInvWiseValueCorrection.class);
	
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
	
	private Label invTotalLabel = new Label("Invoice Grand Total"); //Charge
	private Label invTotalField = new Label();
	
	private Label invTotalCorrLabel = new Label("Invoice Total After Correction"); //Charge
	private Label invTotalCorrField = new Label();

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

	KeyNamePair[] addProdFieldKeyNamePair = null;
	
	int AD_Column_ID = 1402;       


	/////////////////////////////////////////////////////////////
	
	public WBillInvWiseValueCorrection()
	{
	}

	public WBillInvWiseValueCorrection(int window_no,int billCheck_ID,ArrayList lMap,int invoice_ID)
	{
		m_WindowNo=window_no;
		T_BillChecking_ID=billCheck_ID;
		prevlineMap=lMap;
		//billInvList=bill_invList;
		C_Invoice_ID = invoice_ID;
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
			 
			 addProdFieldKeyNamePair = getVATCharge(); //getTaxSection();
			 
			 
			ArrayList invLineList=getAllInvoiceLine(C_Invoice_ID);
			 for(int j=0;j<invLineList.size() ;j++)
			 {
				int C_InvoiceLine_ID = (Integer)invLineList.get(j);
		    	addOrderLineDetail(j+1,C_InvoiceLine_ID);
			}

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getAllInvoiceLine (int inv_ID) {
		ArrayList tax_list=new ArrayList();
		
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		int bp_acc_ID=0;

		String sql = " Select C_InvoiceLine_ID "
				+ " from C_InvoiceLine "
				+ " where isActive='Y' and C_Invoice_ID = "+inv_ID+"";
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
		
		MInvoice inv =  new MInvoice (Env.getCtx(),C_Invoice_ID,null);
		row1.appendCellChild(invTotalLabel,1);
		invTotalLabel.setStyle("font-weight:bold");
		row1.appendCellChild(invTotalField,3);
		invTotalField.setValue(""+inv.getGrandTotal());	
		
		row1.appendCellChild(invTotalCorrLabel,1);
		invTotalCorrLabel.setStyle("font-weight:bold");
		row1.appendCellChild(invTotalCorrField,3);
		invTotalCorrField.setValue("");	

		/*row1.appendCellChild(taxChargeLabel,2);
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
		}*/
		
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
		
		Caption c1=new Caption("Invoice Info");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("Invoice Line Value Correction");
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
		productColRow1.appendCellChild(t1,9);
		
		t1=new Label("Addition");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,6);
		
		t1=new Label("Deduction");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,6);
		
		t1=new Label("");
		t1.setStyle("font-weight:bold;color:black;text-align:center");
		productColRow1.appendCellChild(t1,2);
		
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
		
		//VDS Part === 9
		t=new Label("Amount"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("Service Product");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,4);
		
		
		//TDS Part  === 13
		
		t=new Label("Amount"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);	
		
		t=new Label("Service Product");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,4);
		
		
		//Common Part   === 5
		t=new Label("Net Invoice Line Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow2.appendCellChild(t,2);
		
		t=new Label("Comments");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow2.appendCellChild(t,3);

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
		MInvoice inv = new MInvoice(Env.getCtx(),invl.getC_Invoice_ID(),null);
		MProduct invp = new MProduct(Env.getCtx(),invl.getM_Product_ID(),null);
		X_T_TDSSlab tslb= new X_T_TDSSlab(Env.getCtx(),invl.getT_TDSSlab_ID(),null);
		X_T_TDS ts= new X_T_TDS(Env.getCtx(),tslb.getT_TDS_ID(),null);

		//Basic Part  == 9
		
        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
        productColRow.appendCellChild(new Label(inv.getDocumentNo()),2);
        productColRow.appendCellChild(new Label(invp.getValue()+"-"+invp.getName()),3);
        productColRow.appendCellChild(new Label(""+invl.getLineNetAmt().setScale(2,BigDecimal.ROUND_HALF_UP)),3);
        
        //===VDS Part == 9

        
        WNumberEditor addAmtField = new WNumberEditor("addAmtField", false, false, true, DisplayType.Amount, "");
        addAmtField.addValueChangeListener(this);
        productColRow.appendCellChild(addAmtField.getComponent(),2);   
        //addAmtField.setReadWrite(false);

        MLookup lookupProduct=null;
        try {
		lookupProduct = MLookupFactory.get (Env.getCtx(),m_WindowNo,AD_Column_ID, DisplayType.TableDir,
									Env.getLanguage(Env.getCtx()), "M_Product_ID", 0,
									false, "isActive='Y' and productType='S'" );
	
        }
        catch(Exception e) {
        	e.printStackTrace();
        }
        WTableDirEditor productSearch = new WTableDirEditor("M_Product_ID", true, false, true, lookupProduct);
		//productSearch.addValueChangeListener(this);
        productColRow.appendCellChild(productSearch.getComponent(),4);    

       /* Listbox addProdField = new Listbox();	
		productColRow.appendCellChild(addProdField,4);
		addProdField.addActionListener(this);
		addProdField.setWidth("98%");
		
		addProdField.setRows(1);
		addProdField.setMold("select");
		
		for (int i = 0; i < rulesFieldKeyNamePair.length; i++)
		{
			addProdField.appendItem(rulesFieldKeyNamePair[i].getName(), rulesFieldKeyNamePair[i]);
		}*/  

        
        //===TDS Part   == 13
        WNumberEditor deductAmtField = new WNumberEditor("deductAmtField", false, false, true, DisplayType.Amount, "");
        deductAmtField.addValueChangeListener(this);
        productColRow.appendCellChild(deductAmtField.getComponent(),2);    
       // deductAmtField.setReadWrite(false);
        
        MLookup lookupProduct1=null;
        try {
		lookupProduct1 = MLookupFactory.get (Env.getCtx(),m_WindowNo,AD_Column_ID, DisplayType.TableDir,
									Env.getLanguage(Env.getCtx()), "M_Product_ID", 0,
									false, "isActive='Y' and productType='S'" );
	
        }
        catch(Exception e) {
        	e.printStackTrace();
        }
        WTableDirEditor productSearch1 = new WTableDirEditor("M_Product_ID", true, false, true, lookupProduct1);
		//productSearch1.addValueChangeListener(this);
		productColRow.appendCellChild(productSearch1.getComponent(),4);         
        //Common ==5
        
        Label net_amt=new Label("");
        productColRow.appendCellChild(net_amt,2);  
        net_amt.setValue(""+invl.getLineNetAmt().setScale(2,BigDecimal.ROUND_HALF_UP));

        int p_T_BillTax_ID=0;
        
        for(int j=0;j<prevlineMap.size() ;j++){  
			Vector line1=(Vector)prevlineMap.get(j);
			int p_C_InvoiceLine_ID = (Integer)line1.get(0);
			int p_add_prodID = (Integer)line1.get(1);
        	BigDecimal p_addAmt = (BigDecimal)line1.get(2);
			int p_deduct_prodID = (Integer)line1.get(3);
        	BigDecimal p_deductAmt = (BigDecimal)line1.get(4);
        	BigDecimal p_net_amt = (BigDecimal)line1.get(5);
			p_T_BillTax_ID = (Integer)line1.get(6);

        	if(p_C_InvoiceLine_ID == C_InvoiceLine_ID)
        	{
        		addAmtField.setValue(p_addAmt);
        		productSearch.setValue(p_add_prodID);
        		deductAmtField.setValue(p_deductAmt);
        		productSearch1.setValue(p_deduct_prodID);
        		net_amt.setValue(""+p_net_amt);
        	}
        }
       
		line.add(C_InvoiceLine_ID);
		line.add(addAmtField);
		line.add(productSearch);
		line.add(deductAmtField);
		line.add(productSearch1);
		line.add(net_amt);
		line.add(p_T_BillTax_ID);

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
		
		if (source instanceof Checkbox || source instanceof Radio)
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

		for(int i=0;i<invList.size();i++) {
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			
			WNumberEditor addAmtField = (WNumberEditor)line.get(1);
			WTableDirEditor productSearch = (WTableDirEditor)line.get(2);

			WNumberEditor deductAmtField = (WNumberEditor)line.get(3);
			WTableDirEditor productSearch1 = (WTableDirEditor)line.get(4);
			
			int add_prodID=0;
			if(productSearch.getValue() != null)
				add_prodID=(Integer)productSearch.getValue();
			int deduct_prodID=0;
			if(productSearch1.getValue() != null)
				deduct_prodID=(Integer)productSearch1.getValue();

			Label net_amt = (Label)line.get(5);
			int p_T_BillTax_ID = (Integer)line.get(6);
			
			boolean isAdd = false;
			boolean isDeduct = false;

			if(addAmtField.getValue() != null) {
				BigDecimal addAmt = (BigDecimal)addAmtField.getValue();
				if(addAmt.compareTo(Env.ZERO) < 0) {
					FDialog.error(m_WindowNo, this, "Error","Addition Amount can not be ZERO or Negative. SL : "+(i+1));
					return;
				}
				if(addAmt.compareTo(Env.ZERO) > 0 && add_prodID <= 0){
					FDialog.error(m_WindowNo, this, "Error","Please Select Service Product For Addition. SL : "+(i+1));
					return;
				}
				if(addAmt.compareTo(Env.ZERO) > 0)
					isAdd = true;
			}
			if(deductAmtField.getValue() != null) {
				BigDecimal deductAmt = (BigDecimal)deductAmtField.getValue();
				if(deductAmt.compareTo(Env.ZERO) < 0) {
					FDialog.error(m_WindowNo, this, "Error","Deduction Amount can not be ZERO or Negative. SL : "+(i+1));
					return;
				}
				
				if(deductAmt.compareTo(Env.ZERO) > 0 && deduct_prodID <= 0){
					FDialog.error(m_WindowNo, this, "Error","Please Select Service Product For Deduction. SL : "+(i+1));
					return;
				}	
				if(deductAmt.compareTo(Env.ZERO) > 0)
					isDeduct = true;
			}
			
			if(isAdd == true && isDeduct == true) {
				FDialog.error(m_WindowNo, this, "Error","You can enter either Addition or Deduction Value for same invoice line. SL : "+(i+1));
				return;
			}
									
		}
		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			
			WNumberEditor addAmtField = (WNumberEditor)line.get(1);
			WTableDirEditor productSearch = (WTableDirEditor)line.get(2);

			WNumberEditor deductAmtField = (WNumberEditor)line.get(3);
			WTableDirEditor productSearch1 = (WTableDirEditor)line.get(4);
			
			int add_prodID=0;
			if(productSearch.getValue() != null)
				add_prodID=(Integer)productSearch.getValue();
			int deduct_prodID=0;
			if(productSearch1.getValue() != null)
				deduct_prodID=(Integer)productSearch1.getValue();

			Label net_amtLabel = (Label)line.get(5);
			BigDecimal net_amt =Env.ZERO;
			if(net_amtLabel.getValue() != null && !net_amtLabel.getValue().equals(""))
				net_amt=new BigDecimal((String)net_amtLabel.getValue());
			
			int T_BillTax_ID = (Integer)line.get(6);
			
			BigDecimal addAmt=Env.ZERO;
			BigDecimal deductAmt=Env.ZERO;
			if(addAmtField.getValue() != null) {
				addAmt = (BigDecimal)addAmtField.getValue();									
			}
			if(deductAmtField.getValue() != null) {
				deductAmt = (BigDecimal)deductAmtField.getValue();				
			}

	        boolean isPrevMapExist=false;
	        
        	if(prevlineMap != null && prevlineMap.size() > 0){
				for(int j=0;j<prevlineMap.size() ;j++){  
					Vector line1=(Vector)prevlineMap.get(j);
					int p_C_InvoiceLine_ID = (Integer)line1.get(0);
					int p_add_prodID = (Integer)line1.get(1);
		        	BigDecimal p_addAmt = (BigDecimal)line1.get(2);
					int p_deduct_prodID = (Integer)line1.get(3);
		        	BigDecimal p_deductAmt = (BigDecimal)line1.get(4);
		        	BigDecimal p_net_amt = (BigDecimal)line1.get(5);
					int p_T_BillTax_ID = (Integer)line1.get(6);

		        	if(p_C_InvoiceLine_ID == invoiceLine_ID)
		        	{
		        		line1.set(1,add_prodID);
		        		line1.set(2,addAmt);
		        		line1.set(3,deduct_prodID);
		        		line1.set(4,deductAmt);
		        		line1.set(5,net_amt);
		        		line1.set(6,T_BillTax_ID);
		        		isPrevMapExist=true;
		        	}
		        	
				}
				
				if(isPrevMapExist == false) {
	        		Vector line2=new Vector();
	        		line2.add(invoiceLine_ID);
		        	line2.add(add_prodID);
		        	line2.add(addAmt);
		        	line2.add(deduct_prodID);
		        	line2.add(deductAmt);
		        	line2.add(net_amt);
		        	line2.add(T_BillTax_ID);
		        	
		        	prevlineMap.add(line2);
	        		
	        	}
			}
        	else{
        		if(addAmt.compareTo(Env.ZERO) != 0 || deductAmt.compareTo(Env.ZERO) != 0 ){
		        	Vector line2=new Vector();
		        	line2.add(invoiceLine_ID);
		        	line2.add(add_prodID);
		        	line2.add(addAmt);
		        	line2.add(deduct_prodID);
		        	line2.add(deductAmt);
		        	line2.add(net_amt);
		        	line2.add(T_BillTax_ID);
		        	
		        	dataList.add(line2);
        		}
        	}	        
		}
		
		dispose();
		
	}
	
	private void cmd_selection (Object source)
	{
		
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
		
		BigDecimal net_lineTotal = Env.ZERO;
		
		for(int i=0; i<invList.size(); i++) {
			Vector line = (Vector)invList.get(i);
			int invoiceLine_ID = (Integer)line.get(0);
			
			WNumberEditor addAmtField = (WNumberEditor)line.get(1);
			WTableDirEditor productSearch = (WTableDirEditor)line.get(2);

			WNumberEditor deductAmtField = (WNumberEditor)line.get(3);
			WTableDirEditor productSearch1 = (WTableDirEditor)line.get(4);

			Label net_amt = (Label)line.get(5);
			int p_T_BillTax_ID = (Integer)line.get(6);

			MInvoiceLine invl = new MInvoiceLine(Env.getCtx(),invoiceLine_ID,null);
			MInvoice inv = new MInvoice(Env.getCtx(),invl.getC_Invoice_ID(),null);

			BigDecimal lineAmt=invl.getLineNetAmt();
			BigDecimal net_lineAmt=lineAmt;

			if(addAmtField.getValue() != null) {
				BigDecimal addAmt = (BigDecimal)addAmtField.getValue();
				net_lineAmt=net_lineAmt.add(addAmt);			
			}
			if(deductAmtField.getValue() != null) {
				BigDecimal deductAmt = (BigDecimal)deductAmtField.getValue();
				net_lineAmt=net_lineAmt.subtract(deductAmt);
			}
	        
			net_amt.setValue(""+net_lineAmt);			
			net_lineTotal=net_lineTotal.add(net_lineAmt);
		}
		
		invTotalCorrField.setValue(""+net_lineTotal);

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
