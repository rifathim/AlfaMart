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
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.MDocType;
import org.compiere.model.MInventoryLine;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrder;
import org.compiere.model.MOrderLine;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRequisition;
import org.compiere.model.MRequisitionLine;
import org.compiere.model.MRfQ;
import org.compiere.model.MRfQLine;
import org.compiere.model.MRfQLineQty;
import org.compiere.model.MRfQResponse;
import org.compiere.model.MRfQResponseLine;
import org.compiere.model.MRfQResponseLineQty;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.model.X_C_Order;
import org.compiere.process.ProcessInfo;
import org.sysnova.general.model.MOrderExt;
import org.sysnova.general.model.MOrderLineExt;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRequisitionLineExt;
import org.sysnova.model.MRfQLineExt;
import org.sysnova.model.MRfQResponseExt;
import org.sysnova.model.MRfQResponseLineExt;
import org.sysnova.model.MRfQResponseLineQtyExt;
import org.sysnova.model.X_T_BPPOLine;
import org.sysnova.model.X_T_POPaymentTerm;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Trx;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.util.Clients;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.apps.AEnv;

public class WRfqToPOInfo extends Window implements EventListener , ValueChangeListener 
{
	
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;

	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WRfqToPOInfo.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList invList = new ArrayList();
	private ArrayList invIDList = new ArrayList();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
		
	private Groupbox grpSelectionPanel = new Groupbox();
	
	Trx trx = null;
	Properties ctx = Env.getCtx();
	String trxName="RFQToCreatePO";
		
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
	
	int AD_Org_ID=0;
	int C_rfqresponse_ID=0;
	ArrayList C_rfqresponseline_List=null;;
	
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
	BigDecimal totalAmt1 = Env.ZERO;
	BigDecimal totalAmt2 = Env.ZERO;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalCrAmt = Env.ZERO;
	BigDecimal totalDrAmt = Env.ZERO;
	
	//===============================================
	
	private Label wareHouseLabel = new Label("Warehouse*");
	private Listbox wareHouseField = new Listbox();
	
	private Label DocLabel = new Label("PO Type*");
	private Listbox DocField = new Listbox();
	
	private Label orderDateLabel = new Label("Date Ordered*");
	private WDateEditor orderDateField = new WDateEditor();
	
	private Label supplierField = new Label();
	private Label deliveryDateLabel = new Label("Date Promised*");
	private WDateEditor deliveryDateField = new WDateEditor();
	
	private Label priceListLabel = new Label("Price List*"); 
	private Listbox priceListField =  new Listbox(); 
	
	private Label payTermLabel = new Label("PO Payment Term*");
	private Listbox payTermField = new Listbox();
	
	private Textbox descriptiont = new Textbox();
	int T_POPaymentTerm_ID = 0;
	
	int c_tax_id = 0;
	Listbox taxField=null ;
	BigDecimal taxrate=Env.ZERO;
	private ArrayList taxlist = new ArrayList();
	WNumberEditor vatPriceField=null;
	private Label TotalAmtField = new Label();
	
	int m_warehouse_ID=0;
	int C_DocType_ID = 0;
	int M_PriceList_ID=0;
	int AD_User_ID=0;
	
	//======by ayesha
	private ArrayList m_selectedWinnerResponselineComments_list = new ArrayList();
	//end
	
	public WRfqToPOInfo()
	{
	}

	public WRfqToPOInfo(int window_no,int response_id, ArrayList winner_list, ArrayList selectedWinnerResponselineComments_list)
	{
		m_WindowNo=window_no;
		C_rfqresponse_ID=response_id;
		C_rfqresponseline_List=winner_list;
		m_selectedWinnerResponselineComments_list= selectedWinnerResponselineComments_list; //by ayesha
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
			 createMainPanel();
			 createSelectionPanel();
			 addOrderLine();
			 ArrayList billInv_List=C_rfqresponseline_List; //getResponseLine();
			 for(int i=0;i<billInv_List.size();i++){
				 int bill_MR_ID=(Integer)billInv_List.get(i);
				 addOrderLineDetail(i+1,bill_MR_ID);
			 }
			 addtotalpanel();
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
	int AD_Client_ID=0;
	private WDateEditor confirmDateField = new WDateEditor();
	private void dynParameter() throws Exception
	{
		AD_User_ID=Env.getContextAsInt(Env.getCtx(), "#AD_User_ID");
		
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		MLookup orgL = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor ("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);
		orgField.setValue(AD_Org_ID);
		
		confirmDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		orderDateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		 int status_id=0;
		 for (int i = 0; i < orgL.getSize(); i++)
	     {
	          Object obj = orgL.getElementAt(i);
	          if (obj instanceof KeyNamePair)
	          {
	              KeyNamePair lookupKNPair = (KeyNamePair) obj;
	              int y=lookupKNPair.getKey();
	              if(orgL.getSize()==2 && y!=-1)
	              {
	              	AD_Org_ID=lookupKNPair.getKey();
	              }
	          }
	     }
		 AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		 if(AD_Org_ID > 0 )
		 {
			 status_id=2;
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);
		 setOrgID(AD_Org_ID);
		 AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
	}   //  dynParameter
	/**************************************************************************
	 * 	Create Selection Panel
	 */

	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		grpSelectionPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);	
		parameterLayout.setHeight("100%");
		rows = parameterLayout.newRows();
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		row1.appendCellChild(orgLabel, 1);
		row1.appendCellChild(orgField.getComponent(), 3);
		orgField.setReadWrite(false);
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
		
		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses(AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
		}
		wareHouseField.setWidth("230px");
		row1.appendCellChild(wareHouseLabel,1);
		row1.appendCellChild(wareHouseField,3);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		
		DocLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(DocLabel,1);
		DocField.setRows(1);
		DocField.setMold("select");
		KeyNamePair[] DocFieldKeyNamePair = getDocType();
		
		for (int i = 0; i < DocFieldKeyNamePair.length; i++)
		{
			DocField.appendItem(DocFieldKeyNamePair[i].getName(), DocFieldKeyNamePair[i]);
		}
		row1.appendCellChild(DocField,3);
		DocField.addActionListener(this);
		DocField.setStyle("width:230px");
		DocField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF");
		
		orderDateLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(orderDateLabel,1);
		row1.appendCellChild(orderDateField.getComponent(),3);
						
		deliveryDateLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(deliveryDateLabel,1);
		row1.appendCellChild(deliveryDateField.getComponent(),3);
		//pricelist
 		priceListLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(priceListLabel,1);
		priceListField.setRows(1);
		priceListField.setMold("select");
		KeyNamePair[] priceListFieldKeyNamePair = getPriceList();
		
		for (int i = 0; i < priceListFieldKeyNamePair.length; i++)
		{
			priceListField.appendItem(priceListFieldKeyNamePair[i].getName(), priceListFieldKeyNamePair[i]);
		}
		row1.appendCellChild(priceListField,3);
		priceListField.addActionListener(this);
		priceListField.setStyle("width:230px");
		priceListField.addEventListener(Events.ON_SELECT, this);
		
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background:#F0F8FF; height: 70px");
		
		payTermLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(payTermLabel,1);
		payTermField.setRows(1);
		payTermField.setMold("select");
		KeyNamePair[] payTermFieldKeyNamePair = getpayTermType();
		
		for (int i = 0; i < payTermFieldKeyNamePair.length; i++)
		{
			payTermField.appendItem(payTermFieldKeyNamePair[i].getName(), payTermFieldKeyNamePair[i]);
		}
		row1.appendCellChild(payTermField,3);
		payTermField.addActionListener(this);
		payTermField.setStyle("width:230px");
		payTermField.addEventListener(Events.ON_SELECT, this);
		
		Label Desc = new Label();
		Desc.setValue("Payment Term");
		Desc.setStyle("font-weight: bold");
		row1.appendCellChild(Desc,1);		
		row1.appendCellChild(descriptiont,7);
		descriptiont.setStyle("width:100%;height:100%;left:3%");
		descriptiont.setMultiline(true);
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
		
		Caption c1=new Caption("Create PO");
		grpSelectionPanel.appendChild(c1);
		this.appendChild(grpSelectionPanel);
		grpSelectionPanel.setStyle("background-color:#F5FFFA");

		Caption title2 = new Caption("PO Line Detail");
		title2.setStyle("font-weight: bold;color:#FF0000");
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
	
	private void addtotalpanel() {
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
		
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 11);
		TotalRow.appendCellChild(TotalField.rightAlign(), 1);
		TotalRow.appendCellChild(new Label(), 1);
		TotalRow.appendCellChild(TotalvatField.rightAlign(), 1);
		TotalRow.appendCellChild(TotaltvatField.rightAlign(), 1);
		TotalField.setStyle("font-weight: bold");
		TotalvatField.setStyle("font-weight:bold;");
		TotaltvatField.setStyle("font-weight:bold;");
	}
	
	private Label locationLabel = new Label("Supplier Status");
	private Listbox locationField =  new Listbox();
	int location_ID=0;
	String supplier_status=null;
	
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
		productColRow1.appendCellChild(t,1);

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

		t=new Label("RFQ/Response Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Already PO Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("PO Qty");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Amount");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t = new Label("Tax");
		t.setStyle("font-weight:bold;color: #FB2C36");
	    //productColRow1.appendCellChild(t,1);
        
		t=new Label("VAT");
		t.setStyle("font-weight:bold;color:blue");
		//productColRow1.appendCellChild(t,1);
		
		t=new Label("VDS Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("Is TariffRate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("VAT Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("SD Rate");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
		
		t=new Label("TDS Type");
		t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);
        
        t=new Label("Total");
        t.setStyle("font-weight:bold;color:blue");
		productColRow1.appendCellChild(t,1);

	}
	
	
	private KeyNamePair[] getVAT_Rate() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " select AD_Ref_List_ID,Name from AD_Ref_List WHERE isActive='Y' and AD_Reference_ID = (select AD_Reference_ID"
					+ " from AD_Reference WHERE name='VAT Rate')";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private void addOrderLineDetail (int sl,int responseline_ID)
	{
		productColRow =productRows.newRow();
		if(sl%2==0)
			productColRow.setStyle("border-width:0.1px;background:#F5F5FF");
		else
			productColRow.setStyle("border-width:0.1px;background: #FFF5FF");
		cb = new Checkbox();
 		cb.addActionListener(this);					
		productColRow.appendCellChild(cb,1);
		m_selectionList.add(cb);
		
		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
	
		
		Vector line=new Vector();
		
		MRfQResponseLine rfqResL=new MRfQResponseLine(Env.getCtx(),responseline_ID,null);
		MRfQResponse rfqRes=new MRfQResponse(Env.getCtx(),rfqResL.getC_RfQResponse_ID(),null);
		MRfQ rfq=new MRfQ(Env.getCtx(),rfqRes.getC_RfQ_ID(),null);
		MRfQLine rfqL=new MRfQLine(Env.getCtx(),rfqResL.getC_RfQLine_ID(),null);
		String sql ="select c_rfqResponselineqty_ID from c_RfQResponseLineQty where c_RfQResponseLine_id="+responseline_ID+"";
		int C_RfQResponseLineQty_ID = DB.getSQLValue(null,sql);
		MRfQResponseLineQtyExt rfqordl=new MRfQResponseLineQtyExt(Env.getCtx(),C_RfQResponseLineQty_ID,null);
		
		MRfQLineQty rfqLq=new MRfQLineQty(Env.getCtx(),rfqordl.getC_RfQLineQty_ID(),null);

		MProduct mp=new MProduct(Env.getCtx(),rfqL.getM_Product_ID(),null);
		
		String aa="";
		
        aa=String.valueOf(rfqL.getLine());
        Label lineLabel=new Label(aa);
        productColRow.appendCellChild(lineLabel,1);
    
        aa=String.valueOf(mp.getValue());
        productColRow.appendCellChild(new Label(aa),1);
        
        aa=String.valueOf(mp.getName());
        productColRow.appendCellChild(new Label(aa),3);
        
        MUOM uom=new MUOM(Env.getCtx(),mp.getC_UOM_ID(),null);
        aa=String.valueOf(uom.getUOMSymbol());
        Label t = new Label(aa);
        t.setStyle("text-align: center");
        productColRow.appendCellChild(t,1); 
        //
        BigDecimal rfqQty = Env.ZERO;
        WNumberEditor rfqQtyf = new WNumberEditor("rfqQtyf", false, false, true, DisplayType.Quantity, "");
        rfqQtyf.addValueChangeListener(this);
        rfqQtyf.setReadWrite(false);
 		productColRow.appendCellChild(rfqQtyf.getComponent(),1);		
		if(rfqordl.getQuotationQty() != null && rfqordl.getQuotationQty().compareTo(Env.ZERO) ==1 ) {			
			 rfqQty = rfqordl.getQuotationQty() ;
		}else {
			rfqQty = rfqLq.getQty() ;
		}
		rfqQtyf.setValue(rfqQty);
        //                   
        WNumberEditor alreadyShippedQtyf = new WNumberEditor("alreadyShippedQty", false, false, true, DisplayType.Quantity, "");
        alreadyShippedQtyf.addValueChangeListener(this);
		alreadyShippedQtyf.setReadWrite(false);
		productColRow.appendCellChild(alreadyShippedQtyf.getComponent(),1);
		
		sql = "select coalesce(sum(col.qtyordered),0) from c_orderline col where col.m_product_ID = "+rfqL.getM_Product_ID()+"\n"
	        		+ " 		and  col.c_rfqresponse_id  = "+C_rfqresponse_ID+" and col.line < 9000000 and col.isactive ='Y' ";
        BigDecimal alreadyShippedQty = DB.getSQLValueBD(null, sql, new Object[] {});
        if(alreadyShippedQty == null)
        	alreadyShippedQty = Env.ZERO;
		alreadyShippedQtyf.setValue(""+alreadyShippedQty);
				 
		//
		 BigDecimal poQty = Env.ZERO;
		WNumberEditor toBeShippedQty = new WNumberEditor("toBeShippedQty", false, false, true, DisplayType.Quantity, "");
		toBeShippedQty.setValue(rfqLq.getQty());
		toBeShippedQty.addValueChangeListener(this);
 		productColRow.appendCellChild(toBeShippedQty.getComponent(),1);
		poQty = rfqQty.subtract(alreadyShippedQty);		
		toBeShippedQty.setValue(poQty);
		//
		
		WNumberEditor rfqPrice = new WNumberEditor("rfqPrice", false, false, true, DisplayType.CostPrice, "");
		rfqPrice.setValue(rfqordl.getPrice());
		rfqPrice.setReadWrite(false);
		productColRow.appendCellChild(rfqPrice.getComponent(),1);
				
		BigDecimal poqty = (BigDecimal)toBeShippedQty.getValue();
		
		BigDecimal tamt=poqty.multiply(rfqordl.getPrice());
		WNumberEditor pricef = new WNumberEditor("pricef", false, false, true, DisplayType.Amount, "");
		pricef.setValue(tamt);
		pricef.addValueChangeListener(this);
		pricef.setReadWrite(false);
	    ZKUpdateUtil.setWidth(pricef.getComponent(), "100%");
		productColRow.appendCellChild(pricef.getComponent(),1);
		entertPriceList.add(pricef);
	    
		int tax_id=0;
		ArrayList taxid_list=new ArrayList();
	    Listbox taxField = new Listbox();// line.get(8);
	   // Listbox taxField_id = new Listbox();// line.get(8);
	    KeyNamePair[] taxKeyNamePair = getTax();
		taxField.setRows(1);
		taxField.setMold("select");
		taxField.setName("type");
		for (int i = 0; i < taxKeyNamePair.length; i++)
		{
			taxField.appendItem(taxKeyNamePair[i].getName(), taxKeyNamePair[i]);
			if(taxKeyNamePair!=null && taxKeyNamePair.length ==2)
			{	
				if(taxKeyNamePair[i].getKey() !=-1 && tax_id <=0 )
				{
					taxField.setSelectedIndex(1);
					tax_id=taxKeyNamePair[i].getKey();
				}
			}
			
			if(taxKeyNamePair[i].getKey() > 0 
					&& taxKeyNamePair[i].getKey() == rfqordl.getC_Tax_ID()
					) {
				tax_id=taxKeyNamePair[i].getKey();
				taxField.setSelectedIndex(i);				
			}
		}
		//productColRow.appendCellChild(taxField,1);
		taxField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(taxField, "100%");
		taxlist.add(taxField);
		
		
		Listbox VDSTypeField = new Listbox();
		VDSTypeField.setRows(1);
		VDSTypeField.setMold("select");
		VDSTypeField.setName("time");
		KeyNamePair[] timePair = null ;
		ArrayList<KeyNamePair> list1 = new ArrayList<KeyNamePair>();
		list1.add (new KeyNamePair(1, "VDS Including"));
		list1.add(new KeyNamePair(2, "VDS Excluding"));
		list1.add(new KeyNamePair(3, "VDS Exempted"));
        KeyNamePair[] retValue1 = new KeyNamePair[list1.size()];
        list1.toArray(retValue1);
        timePair=retValue1;
		for (int i = 0; i < timePair.length; i++)
		{
			VDSTypeField.appendItem(timePair[i].getName(), timePair[i]);
		}
		
		if(rfqordl.getVDSIncluding()==true && timePair[0].getKey()==1) {
			VDSTypeField.setSelectedIndex(0);				
		}
		if(rfqordl.getVDSexcluding()==true && timePair[1].getKey()==2) {
			VDSTypeField.setSelectedIndex(1);				
		}
		if(rfqordl.getVDSexempted()==true && timePair[2].getKey()==3) {
			VDSTypeField.setSelectedIndex(2);				
		}
		productColRow.appendCellChild(VDSTypeField,1);
		
		Listbox TariffRateTypeField = new Listbox();
		TariffRateTypeField.setRows(1);
		TariffRateTypeField.setMold("select");
		TariffRateTypeField.setName("time");
		KeyNamePair[] timePair2 = null ;
		ArrayList<KeyNamePair> list2 = new ArrayList<KeyNamePair>();
		list2.add (new KeyNamePair(1, "No"));
		list2.add(new KeyNamePair(2, "Yes"));
        KeyNamePair[] retValue2 = new KeyNamePair[list2.size()];
        list2.toArray(retValue2);
        timePair2=retValue2;
		for (int i = 0; i < timePair2.length; i++)
		{
			TariffRateTypeField.appendItem(timePair2[i].getName(), timePair2[i]);
			if(rfqordl.isTariffRate()==true) {
				//TariffRateTypeField.setSelectedIndex(2);				
			}
		}
		productColRow.appendCellChild(TariffRateTypeField,1);
		
		Listbox VATRateTypeField = new Listbox();
		VATRateTypeField.setRows(1);
		VATRateTypeField.setMold("select");
		VATRateTypeField.setName("type");
		KeyNamePair[] locationKeyNamePair = getVAT_Rate();
		VATRateTypeField.setRows(1);
		VATRateTypeField.setMold("select");
		//VATRateTypeField.setWidth("98%");
		ZKUpdateUtil.setWidth(VATRateTypeField, "100%");
		for (int i = 0; i < locationKeyNamePair.length; i++)
		{
			VATRateTypeField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
			if (rfqordl.getVATRate() != null && !rfqordl.getVATRate().trim().isEmpty()) {
				if(rfqordl.getVATRate().compareTo(locationKeyNamePair[i].getName())==0) {
					VATRateTypeField.setSelectedIndex(i);				
				}
			}
		}
		VATRateTypeField.setEnabled(true);
		VATRateTypeField.addActionListener(this);
		productColRow.appendCellChild(VATRateTypeField,1);
		
		WNumberEditor SDRate = new WNumberEditor("SDRate", false, false,true, DisplayType.Amount, "");
		SDRate.setValue(rfqordl.getSupplementaryDuty());
		//SDRate.addValueChangeListener(this);
		productColRow.appendCellChild(SDRate.getComponent(),1);
		SDRate.setReadWrite(true);
		
		Listbox TDSTypeField = new Listbox();
		TDSTypeField.setRows(1);
		TDSTypeField.setMold("select");
		TDSTypeField.setName("time");
		KeyNamePair[] timePair3 = null ;
		ArrayList<KeyNamePair> list3 = new ArrayList<KeyNamePair>();
		list3.add (new KeyNamePair(1, "TDS Including"));
		list3.add(new KeyNamePair(2, "TDS Excluding"));
		list3.add(new KeyNamePair(3, "TDS Exempted"));
        KeyNamePair[] retValue3 = new KeyNamePair[list3.size()];
        list3.toArray(retValue3);
        timePair3=retValue3;
		for (int i = 0; i < timePair3.length; i++)
		{
			TDSTypeField.appendItem(timePair3[i].getName(), timePair3[i]);
			
		}
		if(rfqordl.getTDSIncluding()==true && timePair3[0].getKey()==1) {
			TDSTypeField.setSelectedIndex(0);				
		}
		if(rfqordl.getTDSexcluding()==true && timePair3[1].getKey()==2) {
			TDSTypeField.setSelectedIndex(1);				
		}		
		if(rfqordl.getTDSexempted()==true && timePair3[2].getKey()==3) {
			TDSTypeField.setSelectedIndex(2);				
		}
		productColRow.appendCellChild(TDSTypeField,1);
		
		
		
		vatPriceField = new WNumberEditor("vatPriceField", false, false, true, DisplayType.Amount, "");
	    vatPriceField.setValue(Env.ZERO);
	    vatPriceField.setReadWrite(false);
	    ZKUpdateUtil.setWidth(vatPriceField.getComponent(), "100%");
	    //productColRow.appendCellChild(vatPriceField.getComponent(),1);
	    entervatPriceList.add(vatPriceField);
		
	    WNumberEditor tvatPriceField = new WNumberEditor("tvatPriceField", false, false, true, DisplayType.Amount, "");
	    tvatPriceField.addValueChangeListener(this);
	    tvatPriceField.setValue(tamt);
	    tvatPriceField.setReadWrite(false);
	    ZKUpdateUtil.setWidth(tvatPriceField.getComponent(), "100%");
	    productColRow.appendCellChild(tvatPriceField.getComponent(),1);
	    entertvatPriceList.add(tvatPriceField);
	    
	    ////////////////////VAT Amount
	    taxrate = getTaxRate(tax_id);
		BigDecimal lineamt= tamt ;
		BigDecimal persent=new BigDecimal(100);
		if(taxrate!=null) 
		{
			persent= (taxrate.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP));
			BigDecimal tvat=Env.ZERO;
			tvat=(persent).multiply(lineamt);
			tvat=tvat.setScale(2, RoundingMode.HALF_UP);
			vatPriceField.setValue(tvat.setScale(2, RoundingMode.HALF_UP));		
			vatamtl = vatamtl.add(tvat);
					
			tvatPriceField.setValue(lineamt.add(tvat));
			
			tvatamtl =tvatamtl.add(lineamt.add(tvat));
		}
		
		tamtl=tamtl.add(tamt);
					  	    	    
		line.add(responseline_ID); //0
		line.add(toBeShippedQty); //1
		line.add(pricef); //2
		line.add(vatPriceField); //3
		line.add(tvatPriceField); //4
		///extra_info
		line.add(mp.getM_Product_ID()); //5
		line.add(mp.getC_UOM_ID());	 //6
		line.add(c_tax_id); //7
		line.add(rfqLq.getQty()); //8
		line.add(rfqordl.getPrice()); //9
		line.add(tamt); //10
		//
		line.add(alreadyShippedQty); //11
		line.add(rfqQty); //12
		///
		line.add(VDSTypeField); //13
		line.add(TariffRateTypeField); //14
		line.add(VATRateTypeField); //15
		line.add(TDSTypeField); //16
		line.add(SDRate);//17
		invList.add(line);
				
		TotalField.setValue(df.format(tamtl));
		TotalvatField.setValue(df.format(vatamtl));
		TotaltvatField.setValue(df.format(tvatamtl));

	}	//	addDisplay
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		
		if(source==wareHouseField) {
			ListItem listitem = wareHouseField.getSelectedItem();
			Object morderFieldvalue =null;
			KeyNamePair morderFieldKeyNamePair = null;
			m_warehouse_ID=0;
			if (listitem != null)
			{
				morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				morderFieldvalue= morderFieldKeyNamePair.getKey();
				m_warehouse_ID= Integer.valueOf( morderFieldvalue+"").intValue();
			}
		}
		else if(source==DocField) {
			ListItem listitem = DocField.getSelectedItem();
			Object morderFieldvalue =null;
			KeyNamePair morderFieldKeyNamePair = null;
			C_DocType_ID = 0;
			if (listitem != null)
			{
				morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				morderFieldvalue= morderFieldKeyNamePair.getKey();
				C_DocType_ID= Integer.valueOf( morderFieldvalue+"").intValue();
			}
		}
		else if(source==priceListField) {
			M_PriceList_ID=0;
			ListItem listitemCust = priceListField.getSelectedItem();
			KeyNamePair cusFieldKeyNamePair = null;
			Object cusFieldvalue=null;
			if (listitemCust != null)
			{
				cusFieldKeyNamePair = (KeyNamePair)listitemCust.getValue();
				cusFieldvalue= cusFieldKeyNamePair.getKey();
				M_PriceList_ID=Integer.valueOf( cusFieldvalue+"").intValue();				
			}			
		}
		else if(source==payTermField) {
			ListItem listitem = payTermField.getSelectedItem();
			Object morderFieldvalue =null;
			KeyNamePair morderFieldKeyNamePair = null;
			T_POPaymentTerm_ID = 0;
			if (listitem != null)
			{
				morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				morderFieldvalue= morderFieldKeyNamePair.getKey();
				T_POPaymentTerm_ID= Integer.valueOf( morderFieldvalue+"").intValue();
			}
			descriptiont.setValue("");
			if(T_POPaymentTerm_ID > 0) {
				X_T_POPaymentTerm paytem = new X_T_POPaymentTerm(Env.getCtx(), T_POPaymentTerm_ID, get_TrxName());
				descriptiont.setValue(paytem.getDescription());
			}
		}
		else if(taxlist.contains(source)) {
			
			int loc = taxlist.indexOf(source);
			
			addtotal();
		}
		else if (source instanceof Label)
		{
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{	 	
			boolean isokay = PO_isCheck();
			if(isokay)
				PO_Save();
		}	
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			dispose();
		}
	}

	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		boolean OK = false;
		confirmPanel.setEnabled("Ok", true);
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
		//
		addtotal();			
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
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_PurchaseOrder))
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
	
	 /**
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	
	/**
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
	
	private KeyNamePair[] getWareHouses(int Org_ID)
	{
		int AD_User_ID =Env.getAD_User_ID(Env.getCtx());		
		String sql = ""
			+"SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse  w" ;
			
			sql=sql+ " WHERE  w.AD_Org_ID="+Org_ID
					+" AND isintransit='N' AND w.value not like '%Godown%' AND w.isActive='Y'"
					+" ORDER BY w.Value";
		return DB.getKeyNamePairs(sql,true);
	}	
	
	private KeyNamePair[] getDocType()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_DocType_ID,name from C_DocType "
				+ " where docbasetype in ('POO') "
				+ " and lower(name) like '%purchase%' "
				+ " and isactive ='Y' "
				//+ " and lower(name) like '%local%' "
				+ " and ad_client_id="+AD_Client_ID
				+ " order by name ";
		return DB.getKeyNamePairs(sql,true);
	}
	private KeyNamePair[] getpayTermType() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " Select T_POPaymentTerm_ID,name from T_POPaymentTerm "
					+ " where ad_client_id="+AD_Client_ID
					+" and isactive = 'Y' "
					+ " order by name ";
			return DB.getKeyNamePairs(sql,true);
	}
	private KeyNamePair[] getPriceList() {
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
			String sql = " 	select m_pricelist_id,name from m_pricelist "
					+ "where isactive='Y' and ad_client_id="+AD_Client_ID+" and issopricelist='N'\n"
					+ " order by name ";
			return DB.getKeyNamePairs(sql,true);
	}
	
	private ArrayList getResponseLine(){
		ArrayList data1=new ArrayList();

		String sql = "Select c_rfqresponseline_id from c_rfqresponseline where c_rfqresponse_id= "+C_rfqresponse_ID
				+" and isActive='Y' ";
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

	private BigDecimal  getTaxRate(int id){
		BigDecimal dbvat = Env.ZERO;
		StringBuffer sql = new StringBuffer("");	
		sql = new StringBuffer("");
		sql.append("select coalesce(rate,0) from  C_Tax where C_Tax_ID ="+id);
		log.fine("InvSQL=" + sql.toString());
		try
		{
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next())
			{
				dbvat=rs.getBigDecimal(1);
			}
		rs.close();
		pstmt.close();
		}
		catch (SQLException ex)
		{
			log.log(Level.SEVERE, sql.toString(), ex);
		}		
		return dbvat;
	}
	
	private KeyNamePair[] getTax()
	{
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sql = " Select C_tax_ID,name from C_tax "
				+ " where  ad_client_id="+AD_Client_ID
				+" and isactive ='Y' and issalestax ='N' "
				+ " order by name ";
		return DB.getKeyNamePairs(sql,true);
	}

	private void addtotal() {
		totalAmt1= Env.ZERO;
		totalAmt2= Env.ZERO;
		totalAmt= Env.ZERO;
		for(int i= 0; i<invList.size();i++) 
		{	
			Vector ln= (Vector) invList.get(i);
			//
			BigDecimal qty=Env.ZERO;  
			BigDecimal price = Env.ZERO;
			BigDecimal lineamt= Env.ZERO;
			taxrate = Env.ZERO;
			BigDecimal persent=new BigDecimal(100);
			BigDecimal tvat=Env.ZERO;
			BigDecimal tamt1 = Env.ZERO;
			BigDecimal tamt2 = Env.ZERO;
			BigDecimal tamt3 = Env.ZERO;
			//
			WNumberEditor poQtyf = (WNumberEditor) ln.get(1);
			if(poQtyf.getValue() != null) {
				qty = (BigDecimal) poQtyf.getValue();
			}
			
			if(ln.get(9) != null)
				price=(BigDecimal) ln.get(9);
			//
			lineamt = qty.multiply(price);
			WNumberEditor tlineamtField = (WNumberEditor)ln.get(2);
			tlineamtField.setValue(lineamt);
			tamt1 = tamt1.add(lineamt);
			
			//
			Listbox line = (Listbox) taxlist.get(i);
			ListItem listitem = line.getSelectedItem();
			int tax_ID=0;
			Object morderFieldvalue =null;
			KeyNamePair morderFieldKeyNamePair = null;
			if (listitem != null)
			{
				morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
				morderFieldvalue= morderFieldKeyNamePair.getKey();
				tax_ID = Integer.valueOf( morderFieldvalue+"").intValue();
				taxrate = getTaxRate(tax_ID);
				if(taxrate!=null) 
				{
					persent= (taxrate.divide(persent).setScale(10, BigDecimal.ROUND_HALF_UP));				
					tvat=(persent).multiply(lineamt);
					tvat=tvat.setScale(2, RoundingMode.HALF_UP);				
				}
			}	
			//									
			WNumberEditor vatPriceField = (WNumberEditor)ln.get(3);
			vatPriceField.setValue(tvat.setScale(2, RoundingMode.HALF_UP));
			tamt2 = tamt2.add(tvat);
			
			WNumberEditor tvatPriceField = (WNumberEditor)ln.get(4);
			tvat=tvat.add(lineamt);
			tvatPriceField.setValue(tvat.setScale(2, RoundingMode.HALF_UP));
			tamt3 = tamt3.add(tvat);
			
			totalAmt1= totalAmt1.add(tamt1);
			totalAmt2= totalAmt2.add(tamt2);
			totalAmt= totalAmt.add(tamt3);
		}
		
		TotalField.setValue(df.format(totalAmt1));
		TotalvatField.setValue(df.format(totalAmt2));
		TotaltvatField.setValue(df.format(totalAmt));
	}
	
	//private void PO_isCheck()
	private boolean PO_isCheck() 
	{
		Timestamp DateTrx = (Timestamp)orderDateField.getValue();
		Timestamp DatePromise = (Timestamp)deliveryDateField.getValue();
		try {
			if(AD_Org_ID<=0){
				FDialog.error(m_WindowNo, "Error", " select Organization");
				return false;
			}
			else if(m_warehouse_ID<=0){
				FDialog.error(m_WindowNo, "Error", " select warehouse");
				return false;
			}
			else if(C_DocType_ID <=0){
				FDialog.error(m_WindowNo, "Error", " Select document type");
				return false;
			}
			else if(DateTrx==null){
				FDialog.error(m_WindowNo, "Error", " Select Ordered Date");
				return false;
			}
			else if(DatePromise==null){
				FDialog.error(m_WindowNo, "Error", "Select Promised Date");
				return false;
			}
			else if(M_PriceList_ID <=0){
				FDialog.error(m_WindowNo, "Error", " Select Pricelist");
				return false;
			}
			else if(descriptiont.getValue()==null){
				FDialog.error(m_WindowNo, "Error", " Select Subject");
				return false;
			}
			
			if(T_POPaymentTerm_ID <=0) {
				FDialog.error(m_WindowNo, "Error", " Select PO Payment Term");
				return false;
			}
			
			isAtLeastOneSelected = false;
			BigDecimal rqty=Env.ZERO; 
			BigDecimal  alreadyShippedQty =Env.ZERO; 
			for (int i = 0; i < invList.size(); i++)
			{
				if(!isSelectionSelected(m_selectionList.get(i))) {
					continue;
				}
				isAtLeastOneSelected= true;
				
				Vector line=(Vector)invList.get(i);
				int responseline_id=(Integer)line.get(0);
				BigDecimal price=(BigDecimal)line.get(9);
				int product_id=(Integer)line.get(5);
				MProduct mp=new MProduct(Env.getCtx(),product_id,null);
				
				MRfQResponseLineExt resl=new MRfQResponseLineExt(ctx,responseline_id, null);
				MRfQLineExt rfqle = new MRfQLineExt(ctx,resl.getC_RfQLine_ID(), null);
				MRequisitionLineExt rl=new MRequisitionLineExt(ctx,rfqle.getM_RequisitionLine_ID(),null);
				MRequisitionExt req=new MRequisitionExt(ctx,rl.getM_Requisition_ID(),null);
				if(req.getUser2_ID() <=0){
 				}
				if(rl.getUser1_ID() <=0){
 				}
				if( rl.getC_Activity_ID() <=0){
				}
				
				BigDecimal qty=Env.ZERO; //  (BigDecimal)line.get(8);
				WNumberEditor poQtyf = (WNumberEditor) line.get(1);
				if(poQtyf.getValue() != null) {
					qty = (BigDecimal) poQtyf.getValue();
				}
				if(qty == null ) {
					FDialog.error(m_WindowNo, this, "Error","Please enter Qty ["+ mp.getName() + "-"+ mp.getValue() + "" + "]");
					return false;
				}
				if(qty.compareTo(Env.ZERO) <= 0 ) {
					FDialog.error(m_WindowNo, this, "Error","Please enter Qty ["+ mp.getName() + "-"+ mp.getValue() + "" + "]");
					return false;
				}
				//				
				rqty=Env.ZERO; 
				if(line.get(12) != null)
					rqty=  (BigDecimal)line.get(12);
				
				alreadyShippedQty =Env.ZERO; 
				if(line.get(11) != null)
					alreadyShippedQty =  (BigDecimal)line.get(11);
				
				if(qty.compareTo((rqty.subtract(alreadyShippedQty)))  == 1) {
					FDialog.error(m_WindowNo, this, "Error","Please enter correct Qty ["+ mp.getName() + "-"+ mp.getValue() + "" + "]");
					return false;
				}
												//
				if(price == null ) {
					FDialog.error(m_WindowNo, this, "Error","Please enter PO Rate ["+ mp.getName() + "-"+ mp.getValue() + "" + "]");
					return false;
				}
				
				if(price.compareTo(Env.ZERO) <= 0 ) {
					FDialog.error(m_WindowNo, this, "Error","Please enter PO Rate ["+ mp.getName() + "-"+ mp.getValue() + "" + "]");
					return false;
				}
				//
				int tax_ID=0;
				Listbox taxline = (Listbox) taxlist.get(i);
				ListItem listitem = taxline.getSelectedItem();
				Object taxFieldvalue =null;
				KeyNamePair taxFieldKeyNamePair = null;
				if (listitem != null)
				{
					taxFieldKeyNamePair = (KeyNamePair)listitem.getValue();
					taxFieldvalue= taxFieldKeyNamePair.getKey();
					tax_ID = Integer.valueOf( taxFieldvalue+"").intValue();
				}
				if(tax_ID <=0){
					/*
					 * FDialog.error(m_WindowNo, "Error", " Select Tax"); return false;
					 */
				}
				
				
			}
			
			if(!isAtLeastOneSelected) {
				FDialog.error(m_WindowNo, "Error", "No product line selected for PO.");
				return false;
			}
			
			//
			String isPeriodOpen = isPeriodOpen(DateTrx);
			if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
				isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
				FDialog.error(m_WindowNo, this, "Error", isPeriodOpen);
				return false;
			}
			//
			int AD_Process_ID = getAD_Process_ID(); 
			int AD_Workflow_ID = getAD_WorkFlow_ID();
			if(AD_Process_ID <= 0){
				FDialog.error(m_WindowNo, this, "Error", "No Process Found With Name Process_Purchase_Order");
				return false;
			}
			if(AD_Workflow_ID <= 0){
				FDialog.error(m_WindowNo, this, "Error", "No Process Found With Name Process_Purchase_Order");
				return false;
			}
			MDocType dt = new MDocType(Env.getCtx(), C_DocType_ID, null);
			
			int supervisor_ID=getSupervisor_ID(Env.ZERO, AD_User_ID, C_DocType_ID);
			if(supervisor_ID<=0){
				FDialog.error(m_WindowNo, this, "Error", "No Supervisor Found For Approval. ["+dt.getName()+"]" );
				return false;
			}
			boolean isApproved =false;
			MUser user = new MUser(Env.getCtx(), supervisor_ID,null);
			MRole[] roles = getRoles(supervisor_ID);
			for (int i = 0; i < roles.length; i++)
			{
				MRole role = roles[i];

				BigDecimal roleAmt = role.getAmtApproval();
				if (roleAmt.compareTo(Env.ZERO) ==1){
					isApproved=true;
					break;
				}								
			}
			if(isApproved ==false) {
				FDialog.error(m_WindowNo, this, "Error", "Role Approved Amount not found for supervisor");
				return false;
			}
									
		}
		catch (Exception e) {
			e.printStackTrace();
			return false;
		}
		
		return true;
	}
	
	private void PO_Save() {
		MRfQResponse res=new MRfQResponse(Env.getCtx(),C_rfqresponse_ID,null);
		if(!res.isComplete())
		{
			FDialog.warn(m_WindowNo, "Complete Response Before Create PO");
			return;
		}
		MOrderExt ord=null;
		MRequisitionExt req=null;
	//	boolean isCommit = false;
		boolean isCommit = true;
		int record_ID =0;
		
		try {
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);
			trx.start();
			if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
			} else {
				info = info + "<font color=red>Error :Transaction: " + get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null) {
					trx.close();
					set_TrxName(null);
				}
				return;
			}
			if (trx.isActive()) {
				
				 
				
				MRfQResponseExt rfqRes11=new MRfQResponseExt(Env.getCtx(),C_rfqresponse_ID,get_TrxName());
				res=new MRfQResponse(Env.getCtx(),C_rfqresponse_ID,get_TrxName()); // by ayesha
				res.setIsSelectedWinner(true);
				//res.save();
				if(!res.save()) {
					isCommit= false;
					String msg = ""+CLogger.retrieveError().getName();
					info = info + msg;
				}
				
				ord=new MOrderExt(ctx, 0, get_TrxName());
				ord.setAD_Org_ID(AD_Org_ID);
				ord.setM_Warehouse_ID(m_warehouse_ID);
				ord.setC_DocType_ID(C_DocType_ID);
				ord.setM_PriceList_ID(M_PriceList_ID);
				ord.setC_BPartner_ID(res.getC_BPartner_ID());
				ord.setDateAcct((Timestamp)orderDateField.getValue());
				ord.setDateOrdered((Timestamp)orderDateField.getValue());
				ord.setDatePromised((Timestamp)deliveryDateField.getValue());
				ord.setIsSOTrx(false);
				ord.setC_DocTypeTarget_ID(C_DocType_ID);
				ord.setSupplier_Status(rfqRes11.getSupplier_Status());
				
				String description = descriptiont.getValue();
				if(T_POPaymentTerm_ID > 0) {
					X_T_POPaymentTerm paytem = new X_T_POPaymentTerm(Env.getCtx(), T_POPaymentTerm_ID, get_TrxName());
					ord.setT_POPaymentTerm_ID(T_POPaymentTerm_ID);
					if(description != null && description.length() > 0) {
						ord.setpaymentTerm_Description(description);
					}else {
						ord.setpaymentTerm_Description(paytem.getDescription());
					}
				}
				
				ord.setC_RfQResponse_ID(C_rfqresponse_ID);
				
				//ord.save();
				if(!ord.save()) {
					isCommit= false;
					String msg = ""+CLogger.retrieveError().getName();
					info = info + msg;
				}
				if(ord.get_ID()>0)
				{
					for (int i = 0; i < invList.size() && isCommit; i++)
					{
						Vector line=(Vector)invList.get(i);
						int responseline_id=(Integer)line.get(0);
						int product_id=(Integer)line.get(5);
						int uom_id=(Integer)line.get(6);
						int tax_id=(Integer)line.get(7);
						
						BigDecimal qty=Env.ZERO; //  (BigDecimal)line.get(8);
						WNumberEditor poQtyf = (WNumberEditor) line.get(1);
						if(poQtyf.getValue() != null) {
							qty = (BigDecimal) poQtyf.getValue();
						}
												
						BigDecimal price=(BigDecimal)line.get(9);
						
						WNumberEditor tlineamtField = (WNumberEditor) line.get(2);
 						BigDecimal ln_amt=(BigDecimal) tlineamtField.getValue() ;
 						
						int tax_ID=0;
						Listbox taxline = (Listbox) taxlist.get(i);
						ListItem listitem = taxline.getSelectedItem();
						Object taxFieldvalue =null;
						KeyNamePair taxFieldKeyNamePair = null;
						if (listitem != null)
						{
							taxFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							taxFieldvalue= taxFieldKeyNamePair.getKey();
							tax_ID = Integer.valueOf( taxFieldvalue+"").intValue();
						}	
						//
						MRfQResponseLine resl=new MRfQResponseLine(ctx,responseline_id, null);
						MRfQLineExt rfqle = new MRfQLineExt(ctx,resl.getC_RfQLine_ID(), null);
 						MRequisitionLineExt rl=new MRequisitionLineExt(ctx,rfqle.getM_RequisitionLine_ID(),null);
						req=new MRequisitionExt(ctx,rl.getM_Requisition_ID(),null);
							
						MOrderLineExt ordl=new MOrderLineExt(ctx, 0, get_TrxName());
						ordl.setAD_Org_ID(AD_Org_ID);
						ordl.setC_Order_ID(ord.get_ID());
						ordl.setM_Product_ID(product_id);
						ordl.setC_UOM_ID(uom_id);
						ordl.setQtyOrdered(qty);
						ordl.setQty(qty);
						ordl.setPriceActual(price);
						ordl.setPriceEntered(price);
						ordl.setLineNetAmt(ln_amt);
						if(tax_ID > 0)
							ordl.setC_Tax_ID(tax_ID);
						else {
							//ordl.setTax();
						}
						ordl.setC_Activity_ID(rl.getC_Activity_ID());
						ordl.setUser2_ID(rl.getUser2_ID());
						ordl.setUser1_ID(rl.getUser1_ID());
						ordl.setM_RequisitionLine_ID(rl.getM_RequisitionLine_ID()); //==added by ayesha
						
						ordl.setC_RfQResponse_ID(C_rfqresponse_ID);
						
						WNumberEditor SDRatee =(WNumberEditor)line.get(17);
						BigDecimal SDRate = (BigDecimal) SDRatee.getValue();
						
						Listbox VATRateTypeField = (Listbox) line.get(15);
						ListItem VATRateTypeitem = VATRateTypeField.getSelectedItem();
						Object VATRateFieldvalue =null;
						KeyNamePair VATRateFieldKeyNamePair = null;
						String VATRateType=null; 
						if (VATRateTypeitem != null)
						{
							VATRateFieldKeyNamePair = (KeyNamePair)VATRateTypeitem.getValue();
							VATRateFieldvalue= VATRateFieldKeyNamePair.getName();
							VATRateType = String.valueOf( VATRateFieldvalue+"");
						}
						
						Listbox TariffRateTypeField = (Listbox) line.get(14);
						ListItem TariffRateTypeitem = TariffRateTypeField.getSelectedItem();
						Object TariffRateFieldvalue =null;
						KeyNamePair TariffRateFieldKeyNamePair = null;
						String TariffRateType=null; 
						if (TariffRateTypeitem != null)
						{
							TariffRateFieldKeyNamePair = (KeyNamePair)TariffRateTypeitem.getValue();
							TariffRateFieldvalue= TariffRateFieldKeyNamePair.getName();
							TariffRateType = String.valueOf( TariffRateFieldvalue+"");
						}
						
						Listbox TDSTypeField = (Listbox) line.get(16);
						ListItem TDSTypeitem = TDSTypeField.getSelectedItem();
						Object TDSFieldvalue =null;
						KeyNamePair TDSFieldKeyNamePair = null;
						String TDSType=null; 
						if (TDSTypeitem != null)
						{
							TDSFieldKeyNamePair = (KeyNamePair)TDSTypeitem.getValue();
							TDSFieldvalue= TDSFieldKeyNamePair.getName();
							TDSType = String.valueOf( TDSFieldvalue+"");
						}
						
						
						Listbox taxField = (Listbox) line.get(13);
						listitem = taxField.getSelectedItem();
						//int tax_ID=0;
						Object morderFieldvalue =null;
						KeyNamePair morderFieldKeyNamePair = null;
						String VDSType=null; 
						if (listitem != null)
						{
							morderFieldKeyNamePair = (KeyNamePair)listitem.getValue();
							morderFieldvalue= morderFieldKeyNamePair.getName();
							VDSType = String.valueOf( morderFieldvalue+"");
						}
						if(tax_ID > 0)
							ordl.setC_Tax_ID(tax_ID);
						if(VDSType!=null) {
							if(VDSType.compareTo("VDS Including")==0) {
								ordl.setVDSIncluding(true);
							}
							if(VDSType.compareTo("VDS Excluding")==0) {
								ordl.setVDSexcluding(true);
							}
							if(VDSType.compareTo("VDS Exempted")==0) {
								ordl.setVDSexempted(true);
							}
						}
						if(TDSType!=null) {
							if(TDSType.compareTo("TDS Including")==0) {
								ordl.setTDSIncluding(true);
							}
							if(TDSType.compareTo("TDS Excluding")==0) {
								ordl.setTDSexcluding(true);
							}
							if(TDSType.compareTo("TDS Exempted")==0) {
								ordl.setTDSexempted(true);
							}
						}
						if(TariffRateType!=null) {
							if(TariffRateType.compareTo("Yes")==0) {
								ordl.setIsTariffRate(true);
							}
						}
						if(VATRateType!=null && VATRateType.length()>1) {
							ordl.setVATRate(VATRateType);
						}
						else {
							ordl.setVATRate(null);
						}
						
						ordl.setSupplementaryDuty(SDRate);
						
						//ordl.save();
						if(!ordl.save()) {
							String msg = ""+CLogger.retrieveError().getName();
							info=info+"<br><font color=red> @ERROR@ <br>"+msg+"</font>"+"\n";
							isCommit= false;
							info = info + msg+" Purchase Order line not saved ." + ordl.getProcessMsg();
						}
					}
					ord.setUser2_ID(req.getUser2_ID());
					ord.setUser1_ID(req.getUser1_ID());
					ord.setAD_User_ID(AD_User_ID);
					ord.setSalesRep_ID(AD_User_ID);
					//ord.save();
					//==========by ayesha
					if(!ord.save() && isCommit) {
						isCommit= false;
						String msg = ""+CLogger.retrieveError().getName();
						isCommit= false;
						info = info + msg+" Purchase Order line not saved ." + ord.getProcessMsg();
					}else {
						res.setC_Order_ID(ord.getC_Order_ID());
						if(!res.save()) {
							isCommit= false;
							String msg = ""+CLogger.retrieveError().getName();
							info = info + msg;
						}
					}
					//end
					//isCommit=true;
				}
				
				
				//=========== update comments
				
				if(isCommit) {
					 ArrayList billInv_List=C_rfqresponseline_List; //getResponseLine();
					 for(int i=0;i<billInv_List.size();i++){
						 int bill_MR_ID=(Integer)billInv_List.get(i);
						MRfQResponseLine rfqResL=new MRfQResponseLine(Env.getCtx(),bill_MR_ID, get_TrxName());
						String cmnt = ""+m_selectedWinnerResponselineComments_list.get(i);
						rfqResL.setHelp(cmnt);
						if(!rfqResL.save()) {
							isCommit= false;
							String msg = ""+CLogger.retrieveError().getName();
							info = info + msg;
						}
					 }
				}
				//end
				
				//approval
				if(isCommit==true )
				{
					ord.setDocAction(MOrder.DOCACTION_Complete);
					int AD_Process_ID = getAD_Process_ID(); 
					int AD_Workflow_ID = getAD_WorkFlow_ID();
					MWorkflow workFlow=new MWorkflow(Env.getCtx(),AD_Workflow_ID,get_TrxName());
    				ProcessInfo pi = new ProcessInfo ("", AD_Process_ID,workFlow.getAD_Table_ID(),ord.get_ID());
    				MWFProcess mprocess=new MWFProcess(workFlow,pi, get_TrxName());
    				boolean processed=mprocess.startWork();
    				System.out.println("test--"+mprocess.getState());
					if(processed == false){
						info=info+"<br><font color=red> @ERROR@ Order No : "+ord.getDocumentNo()+" can not be completed.</font>";
						isCommit=false;
					}
					else{
						if(!ord.save())
						{	String msg = ""+CLogger.retrieveError().getName();
							info=info+"<br><font color=red> @ERROR@ <br>"+msg+"</font>"+"\n";
							isCommit=false;						
							info=info+"<br><font color=red> @ERROR@ Order No : "+ord.getDocumentNo()
							+" can not be updated.</font>"+"\n"+ord.getProcessMsg();
						}else {
							record_ID = ord.get_ID();
						}
					}
				}
				
				//
				
				
				
				if (isCommit) {
					trx.commit();
				} else {
					try {
						isCommit = false;
						trx.rollback();
						System.out.println("Error");
						FDialog.error(m_WindowNo, "Error", "Document not saved when updated." + info);
					} catch (Exception e1) {
						System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
		} // try
		catch (Exception e) {
			System.out.println("Excep" + e.getMessage());
			try {
				trx.rollback();
			} catch (Exception e1) {
				System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			info = "<br><font color=red>Error: Document Not Saved. Please try again.</font>";
		} finally {
			if (isCommit == false) {
				FDialog.error(m_WindowNo, "Error", "Request not Save.Please try again. <br> " + info);
			} else {
				//FDialog.info(m_WindowNo, this, ord.getDocumentNo()+": Document updated successfully.");	
				int m_record_ID = record_ID;
				try {
					FDialog.ask(m_WindowNo, this," <br><font color=blue face=verdana>Make sure your printer is ready.</font><br><font size=2 face=verdana></n>"+ ord.getDocumentNo()+": Document updated successfully." , new Callback<Boolean>() {

						@Override
						public void onCallback(Boolean result) {
							if (result) {									
								printReport(m_record_ID, "Purchase Order Print Format");
							}						 
   						}
					});
				} catch (Exception e2) {
					// TODO: handle exception
				}
			}
			if (trx != null)
				trx.close();
			trx = null;
			dispose();
		}
	}
	
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	public boolean printReport(int  rec_ID, String reportname) 
	{
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ "FROM AD_Process "
				+ "WHERE Name='"+reportname+"'";;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
			return false;
		}
		if (m_Name == null)
			return false;
		MPInstance instance = null;
		try {
			instance = new MPInstance(Env.getCtx(), m_AD_Process_ID, 0);
		} catch (Exception e) {
			return false;
		}
		Boolean ok = instance.save();
		Boolean okpara = false;
		MPInstancePara para = null;
		if (ok) {
			para = new MPInstancePara(Env.getCtx(),instance.getAD_PInstance_ID(), 0);
			para.setParameterName("DocNO");
			okpara = para.save();
			log.fine(para.toString());
		} else {
			return false;
		}
		if (!okpara)
			return false;
		m_pi = new WProcessInfo(m_Name, m_AD_Process_ID);
		m_pi.setAD_User_ID(Env.getAD_User_ID(Env.getCtx()));
		m_pi.setAD_Client_ID(Env.getAD_Client_ID(Env.getCtx()));
		m_pi.setAD_PInstance_ID(instance.getAD_PInstance_ID());
		m_pi.setRecord_ID(rec_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();
		return true;
	} // init

	
	//--Ayesha for checking role amount of supervisor @ 01dec2020
	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+" (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID="+supervisor_id+")";
			PreparedStatement pstmt = null;
			ResultSet rs = null;
			try
			{
				pstmt = DB.prepareStatement (sql, null);
				rs = pstmt.executeQuery ();
				while (rs.next ())
					list.add (new MRole(Env.getCtx(), rs, null));
			}
			catch (Exception e)
			{
				log.log(Level.SEVERE, sql, e);
			}
			finally
			{
				DB.close(rs, pstmt);
				rs = null; pstmt = null;
			}
			m_roles = new MRole[list.size()];
			list.toArray (m_roles);
			return m_roles;
	}
	
	private int getAD_Process_ID(){
		int AD_Process_ID=0; 
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Purchase_Order' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_Process_ID;
	}
	
	private int getAD_WorkFlow_ID(){
		int AD_WorkFlow_ID=0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Purchase_Order' " ;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return AD_WorkFlow_ID;
	}
	private int getSupervisor_ID(BigDecimal totalAt, int AD_User_ID,int c_doctype_id ){
		int supervisor_ID=0; 
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor "
				+ " WHERE AD_User_ID= "+AD_User_ID
				+ " AND C_Doctype_ID="+c_doctype_id;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID=rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return supervisor_ID;
	}
	//
	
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
	}	//	isSelected


}