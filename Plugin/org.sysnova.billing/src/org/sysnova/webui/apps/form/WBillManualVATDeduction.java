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
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MBPartner;
import org.sysnova.model.MBillChecking;
import org.compiere.model.MDocType;
import org.compiere.model.MInvoice;
import org.compiere.model.MInvoiceLine;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;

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

public class WBillManualVATDeduction extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WBillManualVATDeduction.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	//Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillManualVATDeduction";
		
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
	
	private Label chargeLabel = new Label("Product"); //Charge
	private Listbox chargeField = new Listbox();
	
	private Label invLabel = new Label("Invoice");
	private Listbox invField = new Listbox();
	
	private Label invLineLabel = new Label("Invoice Line");
	private Listbox invLineField = new Listbox();	

	private Label bpartnerLabel = new Label("Customer");
	private Label bpartnerField = new Label();
	
	private Label billCheckLabel = new Label("Bill Check No");
	private Label billCheckField = new Label("");
	
	private Label deductedVatAmtLabel = new Label("Deducted VAT Amount (Manual)");
	private WNumberEditor deductedVatAmtField = new WNumberEditor("deductedVatAmtField", false, false, true, DisplayType.Amount, "");
	
	//private Label taxRateLabel = new Label("TAX Rate");
	//private WNumberEditor taxRateField = new WNumberEditor("vatRateField", false, false, true, DisplayType.Amount, "");
	 
	int T_BillChecking_ID=0;
	int C_Charge_ID=0;
	int C_Invoice_ID=0;
	int C_InvoiceLine_ID=0;
	String sectionName="";
	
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
	ArrayList prevAssetMap = new ArrayList();
	
	ArrayList assetDataList = new ArrayList();

	int C_OrderLine_ID=0;
	String prodOwner="";
	
	int M_PriceList_ID=0;
	int M_Product_Category_ID=0;

	//==================================
	private ArrayList shipQtyList = new ArrayList();
	private ArrayList pTypeList = new ArrayList();
	private ArrayList remarkList = new ArrayList();
	private ArrayList ordrAvlList = new ArrayList();

	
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

	/////////////////////////////////////////////////////////////
	
	public WBillManualVATDeduction()
	{
	}

	public WBillManualVATDeduction(int window_no,int billCheck_ID,ArrayList lMap,ArrayList invList)
	{
		m_WindowNo=window_no;
		T_BillChecking_ID=billCheck_ID;
		prevlineMap=lMap;
		//invoiceList=invList;
		initForm();
		this.setHeight("80%");
		this.setWidth("80%");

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
			 
			 for(int j=0;j<prevlineMap.size() ;j++)
			 {
				Vector line1=(Vector)prevlineMap.get(j);
				int p_product_ID = (Integer)line1.get(0);
				int p_invoiceLine_ID = (Integer)line1.get(1);
	        	BigDecimal p_vatAmt = (BigDecimal)line1.get(2);
				int p_T_BillVatDeduction_ID = (Integer)line1.get(3);

		    	addOrderLineDetail(j+1,p_vatAmt,p_product_ID,p_invoiceLine_ID,p_T_BillVatDeduction_ID);

			}

			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	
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
		row1.appendCellChild(billCheckField,3);
		billCheckField.setValue(""+blchk.getDocumentNo());		
		
		MBPartner bp= new MBPartner(Env.getCtx(),blchk.getC_BPartner_ID(),null);
		row1.appendCellChild(bpartnerLabel,2);
		bpartnerLabel.setStyle("font-weight:bold");
		row1.appendCellChild(bpartnerField,3);
		bpartnerField.setValue(""+bp.getValue()+"-"+bp.getName());	

		row1.appendCellChild(chargeLabel,2);
		chargeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(chargeField,3);
		chargeField.addActionListener(this);
		chargeField.setWidth("98%");
		
		KeyNamePair[] chargeFieldKeyNamePair = getTaxCharge();
		chargeField.setRows(1);
		chargeField.setMold("select");
		
		for (int i = 0; i < chargeFieldKeyNamePair.length; i++)
		{
			chargeField.appendItem(chargeFieldKeyNamePair[i].getName(), chargeFieldKeyNamePair[i]);
			if(i==1 && chargeFieldKeyNamePair.length == 2) {
				chargeField.setSelectedIndex(i);
				C_Charge_ID=chargeFieldKeyNamePair[i].getKey();
			}
		}
		
		
		row1=rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(invLabel,2);
		invLabel.setStyle("font-weight:bold");
		row1.appendCellChild(invField,3);
		invField.addActionListener(this);
		invField.setWidth("98%");
		
		KeyNamePair[] invFieldKeyNamePair = getInvoice();
		invField.setRows(1);
		invField.setMold("select");
		
		for (int i = 0; i < invFieldKeyNamePair.length; i++)
		{
			invField.appendItem(invFieldKeyNamePair[i].getName(), invFieldKeyNamePair[i]);
		}
		
		row1.appendCellChild(invLineLabel,2);
		invLineLabel.setStyle("font-weight:bold");
		row1.appendCellChild(invLineField,3);
		invLineField.addActionListener(this);
		invLineField.setWidth("98%");
		
		KeyNamePair[] invLineFieldKeyNamePair = getInvoiceLine(0);
		invLineField.setRows(1);
		invLineField.setMold("select");
		
		for (int i = 0; i < invLineFieldKeyNamePair.length; i++)
		{
			invLineField.appendItem(invLineFieldKeyNamePair[i].getName(), invLineFieldKeyNamePair[i]);
		}
		
		
		/*row1.appendCellChild(taxRateLabel,2);
		taxRateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(taxRateField.getComponent(),2);
		taxRateField.addValueChangeListener(this);*/

		row1.appendCellChild(deductedVatAmtLabel,3);
		deductedVatAmtLabel.setStyle("font-weight:bold");
		row1.appendCellChild(deductedVatAmtField.getComponent(),3);
		deductedVatAmtField.addValueChangeListener(this);
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	private KeyNamePair[] getTaxCharge() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		
		String sql = "";
		
			/*sql = " Select C_Charge_ID,name from C_Charge where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  (name = 'Withholding Tax Payable- Vendors' \n" +
				//	+ "  (name = 'Withholding Tax Payable-Vendors' \n" + 
					" or name = 'Withholding Tax Payable-Directors Remuneration')  "
					+" and ad_client_id="+AD_Client_ID+" order by name "; //like '%"+name.toLowerCase()+"%'
			*/
			
			sql = " Select M_Product_ID,value||'-'||name as pname from M_Product where isActive='Y' and"
					//+ " C_Charge_ID in(  1001781,1000425) "
					+ "  name = 'Withholding VAT Payable-Vendors' \n" 
					+" and ad_client_id="+AD_Client_ID+" order by pname "; //like '%"+name.toLowerCase()+"%'
		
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
		
		Caption c1=new Caption("App Order");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("App Order Line List");
		title2.setStyle("font-weight: bold;color:#FF0000");
		grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:65%;width:100%;top:25%;position:absolute;background-color:#F5FFFA"); //overflow:auto;
		this.appendChild(grptotalPanel);
		 
		confirmPanel.setStyle("height:30px; width:12.5%;top:92.5%; position:absolute; right:2%;overflow:auto");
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
		//m_selectionList.clear();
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
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:98%; width:98%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);

		t=new Label("SL");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,1);
		
		t=new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Invoice No");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,3);	
		
		t=new Label("Invoice Line");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,3);	
		
		t=new Label("Service Product Name"); //Charge
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,4);	
		
		t=new Label("TAX Rate");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,2);
		
		t=new Label("Deducted TAX Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow.appendCellChild(t,2);
		
		t=new Label("Delete");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendCellChild(t,1);

	}
	private void addOrderLineDetail (int sl,BigDecimal vatAmt,int product_ID,int C_InvoiceLine_ID,int T_BillVatDeduction_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
	
		
		Vector line=new Vector();

		//MCharge ch= new MCharge(Env.getCtx(),p_charge_ID,null);
		MProduct ch= new MProduct(Env.getCtx(),product_ID,null);
		MInvoiceLine invl = new MInvoiceLine(Env.getCtx(),C_InvoiceLine_ID,null);
		MInvoice inv = new MInvoice(Env.getCtx(),invl.getC_Invoice_ID(),null);
		MProduct invp = new MProduct(Env.getCtx(),invl.getM_Product_ID(),null);

		String aa="";

        Label lineLabel=new Label(""+sl);
        productColRow.appendCellChild(lineLabel,1);
        productColRow.appendCellChild(new Label(inv.getDocumentNo()),3);
        productColRow.appendCellChild(new Label(invp.getValue()+"-"+invp.getName()+"|"+invl.getLineNetAmt()),3);

        productColRow.appendCellChild(new Label(ch.getName()),4);
        

		WNumberEditor taxAmtField = new WNumberEditor("taxAmtField", false, false, true, DisplayType.Amount, "");
		//taxAmtField.addValueChangeListener(this);
		taxAmtField.setValue(vatAmt);
        productColRow.appendCellChild(taxAmtField.getComponent(),2);       

		line.add(product_ID);
		line.add(C_InvoiceLine_ID);
		line.add(taxAmtField);
		line.add(T_BillVatDeduction_ID);
		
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
		
		if(source == chargeField)
		{
			C_Charge_ID=0;
			ListItem listitemproduct = chargeField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_Charge_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
		}
		else if(source == invField)
		{
			C_Invoice_ID=0;
			ListItem listitemproduct = invField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_Invoice_ID=Integer.valueOf( productFieldvalue+"").intValue();
			}
			
			KeyNamePair[] invLineFieldKeyNamePair = getInvoiceLine(C_Invoice_ID);
			invLineField.removeAllItems();
			C_InvoiceLine_ID=0;
			for (int i = 0; i < invLineFieldKeyNamePair.length; i++)
			{
				invLineField.appendItem(invLineFieldKeyNamePair[i].getName(), invLineFieldKeyNamePair[i]);
			}
		}
		else if(source == invLineField)
		{
			C_InvoiceLine_ID=0;
			ListItem listitemproduct = invLineField.getSelectedItem();
			Object productFieldvalue =null;
			KeyNamePair productFieldKeyNamePair = null;
			if (listitemproduct != null)
			{
				productFieldKeyNamePair = (KeyNamePair)listitemproduct.getValue();
				productFieldvalue= productFieldKeyNamePair.getKey();
				C_InvoiceLine_ID=Integer.valueOf( productFieldvalue+"").intValue();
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
		
		for(int i=0;i<invList.size();i++) {
			Vector line = (Vector)invList.get(i);
			int product_ID = (Integer)line.get(0);
			int invoiceLine_ID = (Integer)line.get(1);
			WNumberEditor vatAmtBox=(WNumberEditor)line.get(2);
			int T_BillVatDeduction_ID=(Integer)line.get(3);

			BigDecimal taxAmt = Env.ZERO;
			
			if(vatAmtBox.getValue() != null) {
				taxAmt=(BigDecimal)vatAmtBox.getValue();
			}
			if(taxAmt.compareTo(Env.ZERO) < 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted VAT Amount must be a positive value.");
				return;
			}
			
		}

		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			
			int product_ID = (Integer)line.get(0);
			int invoiceLine_ID = (Integer)line.get(1);
			WNumberEditor vatAmtBox=(WNumberEditor)line.get(2);
			int T_BillVatDeduction_ID=(Integer)line.get(3);

			BigDecimal vatAmt = Env.ZERO;

			if(vatAmtBox.getValue() != null) {
				vatAmt=(BigDecimal)vatAmtBox.getValue();
			}
		
	        boolean isPrevMapExist=false;
	        
        	if(prevlineMap != null && prevlineMap.size() > 0){
				for(int j=0;j<prevlineMap.size() ;j++){  
					Vector line1=(Vector)prevlineMap.get(j);
					int p_product_ID = (Integer)line1.get(0);
					int p_invoiceLine_ID = (Integer)line1.get(1);
		        	BigDecimal p_vatAmt = (BigDecimal)line1.get(2);
					int p_T_BillVatDeduction_ID=(Integer)line.get(3);

		        	if(p_product_ID == product_ID && p_invoiceLine_ID == invoiceLine_ID )
		        	{
		        		line1.set(2,vatAmt);
		        		isPrevMapExist=true;
		        	}
		        	
				}
				
				if(isPrevMapExist == false) {
	        		Vector line2=new Vector();
		        	line2.add(product_ID);
		        	line2.add(invoiceLine_ID);
		        	line2.add(vatAmt);
		        	line2.add(T_BillVatDeduction_ID);

		        	prevlineMap.add(line2);
	        		
	        	}
			}
        	else{
        		if(vatAmt.compareTo(Env.ZERO) > 0){
		        	Vector line1=new Vector();
		        	line1.add(product_ID);
		        	line1.add(invoiceLine_ID);
		        	line1.add(vatAmt);
		        	line1.add(T_BillVatDeduction_ID);
		        	
		        	dataList.add(line1);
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
		
		if(name.equals("deductedVatAmtField")){
			BigDecimal deductedTaxAmount = Env.ZERO;
			if(deductedVatAmtField.getValue() != null){
				deductedTaxAmount = (BigDecimal)deductedVatAmtField.getValue();
			}
			
			if(deductedTaxAmount.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Deducted TAX Amount must be greater than ZERO.");
				return;
			}
			if(C_Charge_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Please Enter Charge.");
				return;
			}
			if(C_Invoice_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Please Select Invoice.");
				return;
			}
			
			if(C_InvoiceLine_ID <= 0) {
				FDialog.error(m_WindowNo, this, "Error","Please Select Invoice Line.");
				return;
			}
			
			BigDecimal taxRate = Env.ZERO;
			/*if(taxRateField.getValue() != null){
				taxRate = (BigDecimal)taxRateField.getValue();
			}
			
			if(taxRate.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, this, "Error","TAX rate must be greater than ZERO.");
				return;
			}*/
			
			int sl=1;
			for(int i=0;i<invList.size();i++) {
				Vector line = (Vector)invList.get(i);

				int product_ID = (Integer)line.get(0);
				int invoiceLine_ID = (Integer)line.get(1);
				WNumberEditor vatAmtBox=(WNumberEditor)line.get(2);
				int T_BillVatDeduction_ID=(Integer)line.get(3);

				BigDecimal vatAmt = Env.ZERO;

				if(vatAmtBox.getValue() != null) {
					vatAmt=(BigDecimal)vatAmtBox.getValue();
				}
				
				if(product_ID == C_Charge_ID && invoiceLine_ID == C_InvoiceLine_ID) {
					FDialog.error(m_WindowNo, this, "Error","Line exist in the list for selected product and invoice line.");
					return;
				}
				
				sl=sl+1;
			}
			addOrderLineDetail(sl,deductedTaxAmount,C_Charge_ID,C_InvoiceLine_ID,0);
			deductedVatAmtField.setValue(null);
			invLineField.setValue(null);
			C_InvoiceLine_ID=0;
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
