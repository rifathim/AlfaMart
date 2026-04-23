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
 * @work- This form to create payment for one or more than one invoice  *
 * 																		*
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       May 10 , 2017 									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.event.ValueChangeEvent;

import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MActivity;
import org.compiere.model.MAllocationHdr;
import org.compiere.model.MAllocationLine;
import org.compiere.model.MBPartner;
import org.compiere.model.MBank;
import org.compiere.model.MBankAccount;
import org.compiere.model.MClient;
import org.compiere.model.MDiscountSchemaBreak;
import org.compiere.model.MDocType;
import org.compiere.model.MInventory;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MInvoice;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPayment;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRMA;
import org.compiere.model.MRMALine;
import org.compiere.model.MUOM;
 import org.compiere.process.ProcessInfo;
///import org.compiere.report.ReportStarter;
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
 import org.adempiere.util.Callback;
//import org.adempiere.exceptions.ValueChangeEvent;
//import org.adempiere.exceptions.ValueChangeListener;
import org.adempiere.webui.apps.AEnv;

public class WReturnInfo extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WReturnInfo.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="WBillPaymentAndAllocation";
		
	int orgID=0; 
	int m_C_BPartner_ID=0;
	
	private String info="";
	    
	Grid productLayout = new Grid();
	
	Grid grptotalPanelLayout = new Grid();
	Rows productRows = grptotalPanelLayout.newRows();
	Row productRow=null;
	Row productColRow=null;
	
	private Groupbox grptotalPanel = new Groupbox();		
	Panel parameterPanel = new Panel();
	Panel summaryListPanel = new Panel();
	Panel totalPanel = new Panel();

	//=====Schedule Info========
	private Label orgLabel = new Label();
	private WEditor orgField;
	
	
	private Label soLabel = new Label("RMA No");
	private Label soField = new Label();
	
	private Label grandTotalLabel = new Label("Grand Total");
	private Label grandTotalField = new Label();
	
	private Label trxOrgLabel = new Label("Trx Org");
	private Listbox trxOrgField = new Listbox();
	
	private Label activityLabel = new Label("Activity");
	private Listbox activityField = new Listbox();
	
	private Label soDateLabel = new Label("RMA Date");
	private WDateEditor soDateField = new WDateEditor();

	private Label bpartnerLabel = new Label("Business Partner");
	private WSearchEditor bpartnerField = null;
	
	
	int C_Bank_Account_ID=0;
	int C_Activity_ID=0;
	int AD_TrxOrg_ID=0;
	int C_Invoice_ID=0;
	int C_Charge_ID=0;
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
	Checkbox cb = new Checkbox();
	boolean isAtLeastOneSelected;
	DecimalFormat df = new DecimalFormat("#,###.##");
	
	HashMap hm=new HashMap();
	private int	m_WindowNo;
//	ArrayList prevlineMap = new ArrayList();
	ArrayList prevlineMap = new ArrayList();
	private int m_M_Locator_ID=0;
	//==================================
	private ArrayList shipQtyList = new ArrayList();
	Panel HeaderPanel = new Panel();
	Grid entryPanelLayout = new Grid();
	Rows productRows1 = entryPanelLayout.newRows();
	Row productColRow1=null;
	/////////////////////////////////////////////////////
	private ArrayList d_selectionList = new ArrayList();
	boolean ischanged= false;
	/////////////////////////////////////////////////////////////
	private ArrayList entervatPriceList = new ArrayList();
	private ArrayList entertvatPriceList = new ArrayList();
	private ArrayList entertPriceList = new ArrayList();

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	
	//===============================================
	
	public WReturnInfo()
	{
	}

	public WReturnInfo(int window_no,int inv_ID,ArrayList lMap, int M_Locator_ID)
	{
		m_WindowNo=window_no;
		M_RMA_ID=inv_ID;
		prevlineMap=lMap;
		m_M_Locator_ID=M_Locator_ID;
		//invoiceList=invList;
		initForm();
		this.setHeight("90%");
		this.setWidth("90%");

		AEnv.showWindow(this);
	}
	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 */
	int GrossM_rmatype_id=0;
	int invM_rmatype_id=0;
	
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
			 
			 GrossM_rmatype_id=getRMA_Type("Gross Return");
			 invM_rmatype_id =getRMA_Type("Return");
			 
			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 ArrayList billInv_List=getOrderLine();
			 for(int i=0;i<billInv_List.size();i++){
				 int bill_MR_ID=(Integer)billInv_List.get(i);
				 addOrderLineDetail(i+1,bill_MR_ID);

			 }
			 addtotalpanel();
			
			//confirmPanel.addActionListener(Events.ON_CLICK, this);
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
	}	//	init
	
	private ArrayList getOrderLine(){
		ArrayList data1=new ArrayList();

		String sql = "Select m_rmaLine_ID from m_rmaLine where M_RMA_ID= "+M_RMA_ID
				+" and isActive='Y' "
			//	+ "and M_Product_ID > 0 "
				+ "order by line";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				data1.add(rs.getInt(1));
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		return data1;
	}
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();

		//Org
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		
		//  BPartner
		int AD_Column_ID = 2893;        //  C_BPartner.C_BPartner_ID
		MLookup lookupBP = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		bpartnerField = new WSearchEditor("C_BPartner_ID", true, false, true, lookupBP);
		bpartnerField.addValueChangeListener(this);

		df.setMinimumFractionDigits(2);			
	}   //  dynParameter

	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Org"); //17 June 09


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

	    MRMA inv=new MRMA(Env.getCtx(),M_RMA_ID,null);

		row1.appendCellChild(soLabel,1);
		row1.appendCellChild(soField,3);
		soField.setValue(inv.getDocumentNo());		

		row1.appendCellChild(soDateLabel,1);
		row1.appendCellChild(soDateField.getComponent(),3);
		
		if (inv.get_Value("ReturnDate") != null) {
			soDateField.setValue( (Timestamp) inv.get_Value("ReturnDate"));
		}
 		soDateField.setReadWrite(false);
		/*
		row1.appendChild(grandTotalLabel);
		row1.appendChild(grandTotalField);
		grandTotalField.setValue(""+ordr.getGrandTotal().setScale(2, BigDecimal.ROUND_HALF_UP));	
		*/
		
		confirmPanel.setEnabled("Ok", true);
		
	}	//	createSelectionPanel
	
	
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
		
		Caption c1=new Caption("RMA");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("RMA Line Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		//grptotalPanel.appendChild(title2);
		grptotalPanel.setStyle("height:70%; width:99%;left:0%;position:absolute; overflow:auto;background-color:#F5FFFA");
		this.appendChild(grptotalPanel);
				
		grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:99%;top:82%;");
		this.appendChild(grpTotal);		
		
		confirmPanel.setStyle("height:30px; width:12.5%;top:94%; position:absolute; right:2%;overflow:auto");
		this.appendChild(confirmPanel);
		this.setBorder("normal");
		confirmPanel.setEnabled("Ok", true);
		
		
	}	//	createMainPanel
	
	BigDecimal tamtl= Env.ZERO;
	BigDecimal vatamtl= Env.ZERO;
	BigDecimal tvatamtl= Env.ZERO;
	
	private Label TotalLabel = new Label("Total");
	private Label TotalField = new Label();
	private Label TotalvatField = new Label();
	private Label TotaltvatField = new Label();
	private Label TotalDrField = new Label();
	private Label TotalCrField = new Label();
	
	private void addtotalpanel() {
		//grpTotal.setVisible(false);
		if (TotalRows != null) {
			TotalRows.getChildren().clear();
		}
		if (TotalRow != null) {
			TotalRow.getChildren().clear();
		}
		if (TotalListPanel != null) {
			TotalListPanel.getChildren().clear();
		}
		grpTotal.getChildren().clear();
		grpTotal.appendChild(TotalListPanel);
		TotalListPanel.appendChild(TotalLayout);
		TotalRow = TotalRows.newRow();
		TotalLabel.setStyle("font-weight: bold");
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 10);
		//TotalRow.appendCellChild(TotalDrField.rightAlign(), 2);
	///	TotalRow.appendCellChild(TotalCrField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		TotalRow.appendCellChild(TotalvatField.rightAlign(), 1);
		TotalRow.appendCellChild(TotaltvatField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");
	}
	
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
		if(productColRow1 !=null)
		{
			productColRow1.getChildren().clear();
		}
		if(productRows1 !=null)
		{
			productRows1.getChildren().clear();
		}
		
		grptotalPanel.getChildren().clear();
		m_selectionList.clear();
		invList.clear();
		invIDList.clear();
		hm.clear();
		shipQtyList.clear();
		
		d_selectionList.clear();
		
		tamtl= Env.ZERO;
		vatamtl= Env.ZERO;
		tvatamtl= Env.ZERO;
			
		Caption title2 = new Caption("Inventory Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
		//grptotalPanel.appendChild(title2);
		
		HeaderPanel.appendChild(entryPanelLayout);
		HeaderPanel.setStyle("height:35px;width:100%;");		
		grptotalPanel.appendChild(HeaderPanel);
		
		grptotalPanel.appendChild(summaryListPanel);
		summaryListPanel.setStyle("height:80%; width:99%;position:absolute; overflow:auto;");
		summaryListPanel.appendChild(grptotalPanelLayout);
		
		productColRow =productRows.newRow();
		productColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		
		productColRow1 =productRows1.newRow();
		productColRow1.setStyle("border-width:0.1px;background-color :#ADD8E6");

		
		Label t=new Label("Select");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow.appendChild(t);
		
		t=new Label("Delete");
		t.setStyle("font-weight:bold;color:blue");
	//	productColRow1.appendCellChild(t,1);
		
		t=new Label("Line No");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Product Code");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Product Name");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,3);
				
		t=new Label("UOM");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Price");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Loc");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Available Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
	
		t=new Label("Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("VAT");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
        
        t=new Label("Total");
        t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);

	}
	private void addOrderLineDetail (int sl,int invline_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #F5F5F5");
		cb = new Checkbox();
		cb.setSelected(true);
		cb.setEnabled(false);
		cb.addActionListener(this);		
		//m_selectionList.add(cb);
		//productColRow.appendChild(cb);
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		d_selectionList.add(db);
	//	productColRow.appendChild(db);
		
		Vector line=new Vector();
		
		MRMALine ol=new MRMALine(Env.getCtx(),invline_ID,null);
		MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);

		String aa="";
		
        aa=String.valueOf(ol.getLine());
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);
       // lineLabel.addEventListener(Events.ON_CLICK, this);
       // lineLabel.setStyle("cursor: pointer; text-decoration: underline;font-weight:bold;color:blue");
        
       // aa=String.valueOf(mp.getValue()+"-"+mp.getName());
       // productColRow.appendChild(new Label(aa));
              
        aa=String.valueOf(mp.getValue());
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=String.valueOf(mp.getName());
        productColRow.appendCellChild(new Label(aa),3);
        
        MUOM uom=new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);
        aa=String.valueOf(uom.getUOMSymbol());
        Label t = new Label(aa);
        t.setStyle("text-align: center");
        productColRow.appendCellChild(t,1);
        
        aa= ""+df.format(ol.getAmt());
        t = new Label(aa);
      //  t.setStyle("text-align: center");
        productColRow.appendCellChild(t.rightAlign(),1);
        
        if(ol.getM_InOutLine().getM_Locator_ID() > 0) {
			MLocator loc = new MLocator(Env.getCtx(), ol.getM_InOutLine().getM_Locator_ID() , null);
			aa= ""+loc.getValue();
	        t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(),1);
		}else {
			aa= "";
	        t = new Label(aa);
			productColRow.appendCellChild(t.rightAlign(),1);
		}
        
        
        if(GrossM_rmatype_id == ol.getM_RMA().getM_RMAType_ID() && m_M_Locator_ID > 0 ) {
        	BigDecimal avlQty=getavailableQtyGross(ol.getM_Product_ID(),m_M_Locator_ID);
            aa=""+avlQty.setScale(0,BigDecimal.ROUND_FLOOR);
            productColRow.appendCellChild(new Label(aa).rightAlign(),1);
            
        }
        /* 
         else if(GrossM_rmatype_id == ol.getM_RMA().getM_RMAType_ID()) {
        
        	BigDecimal avlQty=getavailableQtyGross(ol.getM_Product_ID(),0);
            aa=""+avlQty.setScale(0,BigDecimal.ROUND_FLOOR);
            productColRow.appendCellChild(new Label(aa).rightAlign(),1);
        }
        */
        else {
        	 BigDecimal avlQty=getavailableQty(ol.getM_Product_ID(),ol.getM_Locator_ID());
             aa=""+avlQty.setScale(0,BigDecimal.ROUND_FLOOR);
             productColRow.appendCellChild(new Label(aa).rightAlign(),1);
             
        }
          
		WNumberEditor toBeShippedQty = new WNumberEditor("toBeShippedQty", false, false, true, DisplayType.Quantity, "");
		toBeShippedQty.setValue(ol.getQty());
		toBeShippedQty.addValueChangeListener(this);
		toBeShippedQty.setReadWrite(false);
		productColRow.appendCellChild(toBeShippedQty.getComponent(),1);
		
		BigDecimal tamt= ol.getQty().multiply(ol.getAmt());
		WNumberEditor pricef = new WNumberEditor("pricef", false, false, true, DisplayType.Amount, "");
		pricef.setValue(tamt);
		pricef.addValueChangeListener(this);
		pricef.setReadWrite(false);
	    ZKUpdateUtil.setWidth(pricef.getComponent(), "100%");
		productColRow.appendCellChild(pricef.getComponent(),1);
		entertPriceList.add(pricef);
	    
	    WNumberEditor vatPriceField = new WNumberEditor("vatPriceField", false, false, true, DisplayType.Amount, "");
	    vatPriceField.addValueChangeListener(this);
	    vatPriceField.setValue(Env.ZERO);
	    vatPriceField.setReadWrite(false);
	    ZKUpdateUtil.setWidth(vatPriceField.getComponent(), "100%");
	    productColRow.appendCellChild(vatPriceField.getComponent(),1);
	    entervatPriceList.add(vatPriceField);
	    
	    WNumberEditor tvatPriceField = new WNumberEditor("tvatPriceField", false, false, true, DisplayType.Amount, "");
	    tvatPriceField.addValueChangeListener(this);
	    tvatPriceField.setValue(tamt);
	    tvatPriceField.setReadWrite(false);
	    ZKUpdateUtil.setWidth(tvatPriceField.getComponent(), "100%");
	    productColRow.appendCellChild(tvatPriceField.getComponent(),1);
	    entertvatPriceList.add(tvatPriceField);
		
		
	    
	  //=================================vat amount
		BigDecimal tvat=Env.ZERO;
		BigDecimal persent=new BigDecimal(100);
		//BigDecimal rate = 
		getTaxRatefromProduct(ol.getM_Product_ID());
		//persent=persent.add(dbvat);
		persent= dbvatfromproduct.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP);
		
		if(dbvatfromproduct!=null) {
			//tvat=(newup.divide(persent,10 , RoundingMode.HALF_UP));
			//tvat=tvat.multiply(dbvat);
			tvat=tamt.multiply(persent);
			tvat=tvat.setScale(2, RoundingMode.HALF_UP);
		}
		if(tvat!=null) {
			vatPriceField.setValue(tvat);
			BigDecimal finalAmt = tamt.add(tvat);			
			tvatPriceField.setValue(finalAmt.setScale(2, RoundingMode.HALF_UP));
			
			tvatamtl=tvatamtl.add(finalAmt);
			vatamtl = vatamtl.add(tvat);
			
		}		    
		tamtl=tamtl.add(tamt);
		
					  	    	    
		line.add(invline_ID);
		line.add(toBeShippedQty);
		line.add(ol.getDescription());
		invList.add(line);
		
		TotalField.setValue(df.format(tamtl));
		TotalvatField.setValue(df.format(vatamtl));
		TotaltvatField.setValue(df.format(tvatamtl));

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

		else if (source instanceof Label)
		{
		
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 			
			payment_isCheck();
			//dispose();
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
	int M_RMA_ID=0;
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
		BigDecimal totalQty=Env.ZERO;

		dataList.clear();
		//hm=prevlineMap;
        
	    MRMA inv=new MRMA(Env.getCtx(),M_RMA_ID,null);

		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			int invline_ID=(Integer)line.get(0);
			WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
			BigDecimal qty=(BigDecimal)toBeShippedQty.getValue();
			MInventoryLine ol=new MInventoryLine(Env.getCtx(),invline_ID,null);
			MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
	        BigDecimal avlQty=getavailableQty(ol.getM_Product_ID(),ol.getM_Locator_ID());
	        
	        if(GrossM_rmatype_id != inv.getM_RMAType_ID()) {
	        
		        if(qty.compareTo(avlQty) > 0){
		        	//FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than available qty for line : "+ol.getLine());
					//return;
		        }
	        }
	        totalQty=totalQty.add(qty);	  
	        dataList.add(line);
		}

		//if(dataList != null && dataList.size() > 0)
		//	hm.put(M_RMA_ID,dataList);
		if(ischanged) {
			//save_iouLine();
		}
		
		dispose();
		
	}
	
	private void save_iouLine( ) {

		
		for (int i = 0; i < invList.size(); i++)
		{
			Vector line=(Vector)invList.get(i);
			int invline_ID=(Integer)line.get(0);
			WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
			BigDecimal qty=(BigDecimal)toBeShippedQty.getValue();
			MInventoryLine ol=new MInventoryLine(Env.getCtx(),invline_ID,null);
			MProduct mp=new MProduct(Env.getCtx(),ol.getM_Product_ID(),null);
	        BigDecimal avlQty=getavailableQty(ol.getM_Product_ID(),ol.getM_Locator_ID());	       
	        if(qty.compareTo(avlQty) > 0){
	        	FDialog.error(m_WindowNo, this, "FillMandatory", "Entered qty is greater than available qty for line : "+ol.getLine());
				return;
	        }
		}
		
		try {

			boolean isCommit = true;
			// ===============================Save=============================
			// Savepoint sp1=null;

			boolean isProcessed = false;

			try {
				trx = null;
				trx = Trx.get(Trx.createTrxName("saveIUILine"), true);
				trx.start();

				if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
				} else { // Transaction is not active
					info = info + "<font color=red>Error :Transaction: " + get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null) {
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, this, info + "<br>" + "Inventory Not Save");
					return;
				}
				if (trx.isActive()) {
					if (isCommit) {
						for (int i = 0; i < invList.size(); i++)
						{
							Vector line=(Vector)invList.get(i);
							int invline_ID=(Integer)line.get(0);
							WNumberEditor toBeShippedQty=(WNumberEditor)line.get(1);	
							BigDecimal qty=(BigDecimal)toBeShippedQty.getValue();
							MInventoryLine ol=new MInventoryLine(Env.getCtx(),invline_ID,get_TrxName());
							ol.setQtyInternalUse(qty);      
							if(!ol.save()) {
								isCommit = false;
								info= "Inventory Line not updated.";
							}
						}
					}
					if (isCommit) {
						// trx.getConnection().commit();
						trx.commit();
						// FDialog.info(m_WindowNo, form, "Document Voided successfully.");
						// SessionManager.getAppDesktop().closeActiveWindow();
					} else {
						try {
							isCommit = false;
							// trx.getConnection().rollback(sp1);
							trx.rollback();
							System.out.println("Error");
							// isSave=false;
							FDialog.error(m_WindowNo, "Error", "Document not saved when updated." + info);
						} catch (Exception e1) {
							System.out.println("trx Rollback Excep" + e1.getMessage());
						}
					}

				}
			} // try
			catch (Exception e) {
//						/isMovementCreated=false;
				System.out.println(
						"Document void run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% " + e.getMessage());
				// isSave=false;
				System.out.println("Excep" + e.getMessage());
				try {
					// trx.getConnection().rollback(sp1);
					trx.rollback();
				} catch (Exception e1) {
					System.out.println("trx Rollback Excep" + e1.getMessage());
				}
				System.out.println("Transaction has rollbacked");
				// No Production order created
				info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			} finally {
				if (isCommit == false) {
					FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
				} else {
					FDialog.info(m_WindowNo, this, "Document updated successfully.");					
				}
				if (trx != null)
					trx.close();
				trx = null;
			}
		} catch (Exception e1) {
			e1.printStackTrace();
		}

	}


	private BigDecimal getavailableQty(int m_pro_ID,int locator_ID){

		StringBuffer sql = new StringBuffer("");
		
		BigDecimal qty=Env.ZERO;
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable "
				+ "FROM M_StorageOnHand s " +
				" WHERE s.M_Product_ID =" +m_pro_ID +
				" AND s.m_locator_id= "+locator_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					qty=rs.getBigDecimal(1);
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	
	}
	private BigDecimal getavailableQtyGross(int m_pro_ID,int locator_ID){

		StringBuffer sql = new StringBuffer("");
		
		String  extq= "";
		if(locator_ID > 0) {
			extq=extq+" AND s.m_locator_id= "+locator_ID+" ";
		}
		
		BigDecimal qty=Env.ZERO;
		
		sql.append( "SELECT coalesce(sum(s.qtyonhand) ,0) AS QtyAvailable "
				+ "FROM M_StorageOnHand s " +
				" WHERE s.M_Product_ID =" +m_pro_ID +
				" and qtyonhand > 0"
			//	" AND s.m_locator_id= "+locator_ID
				+"");

		System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				if(rs.getBigDecimal(1) != null)
					qty=rs.getBigDecimal(1);
				
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return qty;
	
	}
	private void cmd_selection (Object source)
	{
		if (d_selectionList.contains(source)) {
			int loc = d_selectionList.indexOf(source);
			Checkbox db = (Checkbox) d_selectionList.get(loc);

			try {
				FDialog.ask(m_WindowNo, this, "Do you want to delete? ", new Callback<Boolean>() {

					@Override
					public void onCallback(Boolean result) {
						if (result) {
							Vector line=(Vector)invList.get(loc);
							int invline_ID=(Integer)line.get(0);
							MInventoryLine ol=new MInventoryLine(Env.getCtx(),invline_ID,get_TrxName());
							if(!ol.delete(false)) {
								FDialog.error(m_WindowNo, "Error", "Line not deleted.Please try again. <br> ");
								return;

							}else {
								addOrderLine();
								 ArrayList billInv_List=getOrderLine();
								 for(int i=0;i<billInv_List.size();i++){
									 int bill_MR_ID=(Integer)billInv_List.get(i);
									 addOrderLineDetail(i+1,bill_MR_ID);

								 }
							}							
														
						} else {
							db.setSelected(false);
						}
					}
				});
			} catch (Exception e) {
				// TODO: handle exception
			}
		}
		//log.log(Level.SEVERE, "not found - " + source);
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
		MOrder ordr=new MOrder(Env.getCtx(),M_RMA_ID,null);

		if(name.equals("toBeShippedQty")){
			ischanged= true;
		}
		
		if(((String)name).equals("AD_Org_ID"))
		{
			if(value !="")
			{	
				AD_Org_ID=Integer.parseInt((""+value));
			}
			else
			{
				AD_Org_ID=0;
			}
			
		}

		
		else if (name.equals("C_BPartner_ID"))
		{
			if(value !=null)
			{
				bpartnerField.setValue(value);
				m_C_BPartner_ID = ((Integer)value).intValue();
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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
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
	
	private int getRMA_Type(String name){
		int type_ID=0;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());

		Boolean firstTaxID=true;
		String sql = "";
		try
		{
			sql = ("select M_RMAType_ID,name from M_RMAType " +
					" where AD_Client_ID=" +AD_Client_ID+
					" AND isActive='Y' AND lower(name) = '" +name.toLowerCase() +"'"
				);
			pstmt = DB.prepareStatement(sql.toString(), null);
			rs = pstmt.executeQuery();
			if (rs.next())
			{
				type_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return type_ID;
	}
	
	BigDecimal dbvatfromproduct=Env.ZERO;
	private void  getTaxRatefromProduct(int id){

		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append(
				"select coalesce(tx.rate,0) "
				+ " from  M_Product mp "
				+ "	left join C_Tax tx on (mp.C_TaxCategory_ID = tx.C_TaxCategory_ID "
				+ " 	and tx.isSalesTax='Y' and tx.isActive='Y' ) "
				+ " where mp.M_Product_ID ="+id);

		//System.out.println("getProductinfo sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
		
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				dbvatfromproduct=rs.getBigDecimal(1);

			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		

	}
}
