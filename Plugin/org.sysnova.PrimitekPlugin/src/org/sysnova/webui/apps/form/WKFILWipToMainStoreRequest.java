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
 * @work- create drafted movement document for ice cream Production		*		  						
 * 																		*
 * @author Rifatul Islam Him											*
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0       jan 23 , 2013									*
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.exceptions.DBException;
import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.component.Button;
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
import org.adempiere.webui.component.VerticalBox;
import org.adempiere.webui.editor.WDateEditor;
import org.adempiere.webui.editor.WEditor;
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WSearchEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;

import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;

import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.GridField;
import org.compiere.model.GridWindow;
import org.compiere.model.MAttributeInstance;
import org.compiere.model.MClient;
import org.compiere.model.MDocType;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MMailText;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRole;
import org.compiere.model.MUser;
import org.compiere.model.MWarehouse;
import org.compiere.model.PO;

import org.sysnova.model.X_T_Requisition;
import org.sysnova.model.X_T_RequisitionLine;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.eevolution.model.MPPProductBOM;
import org.eevolution.model.MPPProductBOMLine;
import org.sysnova.model.MPPProductBOMLineExt;
///import org.libero.model.MPPOrder;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;
import org.zkoss.zul.Radiogroup;

/**
 * 
 * This WIcecreamProductionRequest is for send drafted movement Request for ice cream Production
 *	@author Rifatul Islam Him
 * 
 * 	@Sysnova Information Systems Limited
 * 
 *	 @version v 1.0   2013/1/15 10:27 AM  
 *		versionNo 2.0 (November 18, 2013)-Rifat
 */
public class WKFILWipToMainStoreRequest extends CustomViewFormFactory implements IFormController, EventListener, ValueChangeListener
{
	private static final long serialVersionUID = 1L;
	/**	Optional Transaction		*/
	private String			m_trxName = null;
	
	/**	Product to create BOMs from	*/
	private MProduct m_product;
	
	/** BOM Qty						*/
	private BigDecimal m_qty = Env.ONE;
	
	/**	Logger			*/
	private static CLogger log = CLogger.getCLogger(WKFILWipToMainStoreRequest.class);
	
	/**	List of all selectors		*/
	private ArrayList m_selectionList = new ArrayList();
	private ArrayList mfgselectionList = new ArrayList();
	
	/**	List of all quantities		*/
	private ArrayList<Textbox> m_qtyList = new ArrayList<Textbox>();
	
	private ArrayList<BigDecimal> m_req_qty = new ArrayList<BigDecimal>();
	private ArrayList<WNumberEditor> m_req_qty_final = new ArrayList<WNumberEditor>();
	
	
	/**	List of all products		*/
	private ArrayList<Integer> m_productList = new ArrayList<Integer>();
	
	/** Alternative Group Lists		*/
	private HashMap<String, Radiogroup> m_buttonGroups = new HashMap<String,Radiogroup>();

	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	
	private VerticalBox selectionPanel = new VerticalBox();
	private Listbox productField = new Listbox();
	private Textbox productQty = new Textbox();
	
	private Label orgLabel = new Label();
	private WEditor orgField;
	private Label locatorLabel = new Label();
	
	private Groupbox grpSelectionPanel = new Groupbox();
	
	private Groupbox grpSelectProd = new Groupbox();
	private Groupbox grpSelectMFG = new Groupbox();
	Timestamp datefrom_select=null;
	Timestamp dateto_select=null;
	
	////////////////////////////////////////////////////////////////////////
	/** MWindow                 */
	
	/** Other parameters   */
	//10 may change
//	Trx trx = null;
//	String trxName="ProductionTrx";

	String trxName=Trx.createTrxName("WTM");
	Trx trx = null;
	
	Properties ctx = Env.getCtx();
	MAttributeInstance mAttributeInstance=null;
	int M_AttributeSetInstance_ID=0;
	/**	List of all m_attributesetInsList		*/
	
	GridField m_gridField=null;
	
	private Groupbox xtaProdMainPanel = new Groupbox();
	private Groupbox xtaProdSubPanel = new Groupbox();
    /** Button to add extra product*/
    
    private Label dateLabel = new Label();
	private WDateEditor dateField = new WDateEditor();

	private Label mfgdateLabelfrom = new Label();
	private WDateEditor mfgdateFieldfrom = new WDateEditor();
	private Label mfgdateLabelTO = new Label("To");
	private WDateEditor mfgdateFieldTo = new WDateEditor();
	
	Panel parameterPanel = new Panel();
	private Listbox wareHouseField = new Listbox();
	private Listbox wareHouseField1 = new Listbox();
	private Listbox locatorField = new Listbox();
	private Label wareHouseLabel = new Label();
	private Label wareHouseLabel1 = new Label();
	private int AD_Org_ID=0;
	private int IceCream_Org_ID=1000002;
	//private int IceCream_Org_ID=11;
	private int FrozenFood_Org_ID=1000003;
	private int M_Locator_ID=0;
	int ad_warehouse_id=0;
	int ad_warehouse_id1=0;
	int lblnbr=1;
	
	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow=null;
	private WNumberEditor productReqAmt = new WNumberEditor();
	Row productColRow=null;
	Panel productListPanel = new Panel();
	private String info="";
	private String Movement_docNO="";
	int M_Production_ID=0;
	//private Splitter splitPane	= new Splitter();
	HashMap givenProductList_hm=new HashMap();
	int statusID=0; 
	boolean isSave=false; 
	boolean isEntered=false; 
	String versionNo="versionNo 2.0 (November 18, 2013)-RiFat"; 
	HashMap  totalQtyMap=new HashMap ();
	
	private Textbox description = new Textbox();
	private Button srcbtn = new Button();
	private Button editbtn = new Button();
	private Button addbtn = new Button();
	private Button voidbtn = new Button("MFG Order Void");
	
	Panel mfgListPanel = new Panel();
	Grid mfgLayout = new Grid();
	Rows mfgRows = mfgLayout.newRows();
	Row mfgRow=null;
	
	/////////////////////////////////////////////////////////////
	private ArrayList  m_avalWHToQtyList = new ArrayList<Integer>();
		
	private Listbox MFGNoField = new Listbox();
	int M_ProductionBatch_ID =0;
	
	private Listbox MFGBatchNoField = new Listbox();
	String batchNo="";
	/////////////////////////////////////////////////////////////

	
	/**
	 *	Initialize Panel
	 *  @param WindowNo window
	 *  @param frame parent frame
	 *  
	 */
	private CustomForm form = new CustomForm();
	int m_WindowNo=form.getWindowNo();
	public WKFILWipToMainStoreRequest()
	{
		log.info("");
		try
		{
			 Env.setContext(Env.getCtx(), m_WindowNo, "", "");
			 confirmPanel = new ConfirmPanel(true);
			 dynParameter();
				try
				{
					 confirmPanel = new ConfirmPanel(true);
					 dynParameter();
					 int StatusID =getStatusID();
					 int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
					 if(StatusID==0)
					 {
						String sms="Don't Login with * Organization"; 
						FDialog.warn(m_WindowNo,sms, "Error");
						return ;
						 
					 }
					 else{
						 /**
						  * Rifat Added 19-16-2014
						  * User should not login With Wrong Warehouse
						  
						 int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
						 MWarehouse wh=new MWarehouse(Env.getCtx(),loginWarHouse,null);
						 if(!wh.getName().endsWith("WIP Store")){
							 String sms="You Need To Login With Right Warehouse- WIP Store"; 
							 FDialog.warn(m_WindowNo,sms, "Error");
							 return ;
								 
						 }
						 */
						 createSelectionPanel();

					 }
					//	Center
					//createMainPanel();
					confirmPanel.addActionListener(Events.ON_CLICK, this);
				}
				catch(Exception e)
				{
					log.log(Level.SEVERE, "", e);
				}
		}
		catch(Exception e)
		{
			log.log(Level.SEVERE, "", e);
		}
		//sizeIt();
	}	//	init
	/**
	 * 	Dispose
	 */
	public void dispose()
	{
		if (selectionPanel != null)
			selectionPanel.getChildren().clear();
		
		
		if (m_selectionList != null)
			m_selectionList.clear();
		
		
		if (m_productList != null)
			m_productList.clear();
		
		
		if (m_qtyList != null)
			m_qtyList.clear();
		
		
		if (m_buttonGroups != null)
			m_buttonGroups.clear();
		
		if (grpSelectProd != null)
			grpSelectProd.getChildren().clear();
		
		if (grpSelectMFG != null)
			grpSelectMFG.getChildren().clear();
		
		conSelectionList.clear();
		
	}	//	dispose
	
	/**
	 *  Initialize Parameter fields
	 *  @throws Exception if Lookups cannot be initialized
	 */
	//WNumberEditor issueQty = new WNumberEditor();
	private void dynParameter() throws Exception
	{
		Properties ctx = Env.getCtx();
		//  Organization
		
		MLookup orgLookup = MLookupFactory.get (ctx, m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor(orgLookup, "AD_Org_ID", "", false, false, true);
		orgField.addValueChangeListener(this);
		AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		
		int AD_Column_ID = 1402;   
		MLookup lookupProduct = MLookupFactory.get (Env.getCtx(), m_WindowNo, 0, AD_Column_ID, DisplayType.Search);
		addproductSearch = new WSearchEditor("M_Product_ID", true, false, true, lookupProduct);
		addproductSearch.addValueChangeListener(this);
		
		//issueQty = new WNumberEditor("issueQty", false, false,true, DisplayType.Quantity, "");
		
	//  Date set to Login Date
		dateField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		mfgdateFieldfrom.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		mfgdateFieldTo.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		
		 int status_id=0;
		 for (int i = 0; i < orgLookup.getSize(); i++)
	     {
          Object obj = orgLookup.getElementAt(i);
          if (obj instanceof KeyNamePair)
          {
          	
              KeyNamePair lookupKNPair = (KeyNamePair) obj;
              int y=lookupKNPair.getKey();
              if(orgLookup.getSize()==2 && y!=-1)
              {
              	AD_Org_ID=lookupKNPair.getKey();
              }
              else
              {
              	//System.out.println("else orgL.getSize()::"+orgL.getSize()+"y="+y);
              }
          }
	     }
		 
		 if(AD_Org_ID!=0)
		 {
				KeyNamePair[] keyNamePair = getWareHouses(""+AD_Org_ID);
				if(keyNamePair!=null && keyNamePair.length==2)
				{
					status_id=2;
				}
				else
				{
					status_id=1;
				}
		 }
		 else
		 {
			 status_id=0; 
		 }
		 setStatusID(status_id);

	}   //  dynParameter
	/******************************Frozen Food********************************************
	 * 	Create Selection Panel
	 *	@param order
	 *	@param invoice
	 *	@param project
	 */
	
	private void createSelectionPanel ()
	{
		orgLabel.setValue("Organization");
		orgLabel.setTooltiptext(versionNo); 
		locatorLabel.setValue(Msg.translate(Env.getCtx(), "M_Locator_ID"));
		wareHouseLabel.setValue("Warehouse");
		wareHouseLabel1.setValue("Requisition To");
		
		dateLabel.setText(Msg.getMsg(Env.getCtx(), "Request Date"));
		Label lblProduct = new Label(Msg.translate(Env.getCtx(), "M_Product_ID"));
		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();
		
		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("95%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();

		row1 = rows.newRow();
		orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		row1.appendCellChild(orgLabel,1);
		orgLabel.setStyle("font-weight:bold");
		row1.appendCellChild(orgField.getComponent(),2);
		
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses1(""+AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		int select=0;
		int wareHouseId=0;
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		getLocator(loginWarHouse);
		for (int i = 0; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(wareHouseKeyNamePair[i].getKey() !=-1)
			{
				wareHouseId=wareHouseKeyNamePair[i].getKey();
				if(loginWarHouse==wareHouseId){
					ad_warehouse_id=wareHouseId;
					select=i;
				}
			}
		}
		if(wareHouseKeyNamePair!=null && wareHouseKeyNamePair.length >1)
		{	
			wareHouseField.setSelectedIndex(select);
		}
		wareHouseField.setEnabled(false);
		row1.appendCellChild(wareHouseLabel,1);
		wareHouseLabel.setStyle("font-weight:bold");
		row1.appendCellChild(wareHouseField,2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		
		////towareHouse
		wareHouseKeyNamePair = getWareHousesTo(""+AD_Org_ID);
		wareHouseField1.setRows(1);
		wareHouseField1.setMold("select");
		
		for (int i = 1; i < wareHouseKeyNamePair.length; i++)
		{
			wareHouseField1.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if(ad_warehouse_id1 <= 0)
			{
				ad_warehouse_id1=wareHouseKeyNamePair[i].getKey();
			}
		}
		row1.appendCellChild(wareHouseLabel1,1);
		wareHouseLabel1.setStyle("font-weight:bold");
		row1.appendCellChild(wareHouseField1,2);
		wareHouseField1.addEventListener(Events.ON_SELECT, this);
		
		dateLabel.setStyle("font-weight:bold");
		row1.appendCellChild(dateLabel,1);
		row1.appendCellChild(dateField.getComponent(),2);
		dateField.addValueChangeListener(this);
				
		row1 = rows.newRow();
				
		mfgdateLabelfrom.setStyle("font-weight:bold");
		row1.appendCellChild(mfgdateLabelfrom,1);
		mfgdateLabelfrom.setValue("MFG From");
		row1.appendCellChild(mfgdateFieldfrom.getComponent(),2);
		mfgdateFieldfrom.addValueChangeListener(this);
		row1.appendCellChild(mfgdateFieldTo.getComponent(),2);
		mfgdateFieldTo.addValueChangeListener(this);
		
		Label MFGNoLabel = new Label("MFG Batch No");
		MFGNoLabel.setStyle("font-weight: bold");
		KeyNamePair[] keyNamePair = getMFGOrdersBatch();
		MFGBatchNoField.setRows(1);
		MFGBatchNoField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++) {
			MFGBatchNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(MFGNoLabel.rightAlign(), 1);
		row1.appendCellChild(MFGBatchNoField, 2);
	//	MFGBatchNoField.setStyle("width:170px");
		ZKUpdateUtil.setWidth(MFGBatchNoField,"100%");
		MFGBatchNoField.addEventListener(Events.ON_SELECT, this);
				
		MFGNoLabel = new Label("MFG Plan No");
		MFGNoLabel.setStyle("font-weight: bold");
		keyNamePair = getMFGOrders(batchNo);
		MFGNoField.setRows(1);
		MFGNoField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++) {
			MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendCellChild(MFGNoLabel.rightAlign(), 1);
		row1.appendCellChild(MFGNoField, 2);
	//	MFGNoField.setStyle("width:170px");
		ZKUpdateUtil.setWidth(MFGNoField,"100%");
		MFGNoField.addEventListener(Events.ON_SELECT, this);
		
		
		/*
		Label lblQty = new Label(Msg.translate(Env.getCtx(), "Qty"));
		productQty.setValue("1");
		
		KeyNamePair[] keyNamePair = getProducts();
		productField.setRows(1);
		productField.setMold("select");
		for (int i = 0; i < keyNamePair.length; i++)
		{
			productField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
		}
		row1.appendChild(lblProduct);
		//row1.appendChild(productField);
		row1.appendCellChild(productField,3);
		//productField.setStyle("width:250px");
		productField.addEventListener(Events.ON_SELECT, this);

		row1.appendChild(lblQty.rightAlign());
		//row1.appendChild(productQty);
		row1.appendCellChild(productQty,3);
		productQty.addEventListener(Events.ON_CHANGE, this);
		*/
	/*	String tooltiptext="Enter move Document number & Press Here.";
		srcbtn.setTooltiptext(tooltiptext);
		srcbtn.setStyle("height: 33px");
		srcbtn.setWidth("100px");
		srcbtn.setLabel("Search");
		srcbtn.setImage(ThemeManager.getThemeResource("images/Find24.png"));
		row1.appendCellChild(srcbtn,2);
		srcbtn.setVisible(true); 
		srcbtn.addEventListener(Events.ON_CLICK, this);
		
		Grid parameterLayout2 = new Grid();
		parameterLayout2.setHeight("95%");
		parameterPanel.appendChild(parameterLayout2);
		rows = parameterLayout2.newRows();
		row1 = rows.newRow();
		row1 = rows.newRow();
		Label Desc =new Label();
		Desc.setValue("Remarks:");
		Desc.setStyle("");
		row1.appendCellChild(Desc,1);
		description.setMultiline(true);
		row1.appendCellChild(description,5);
		description.setStyle("width:300px;left:0%");
		
		productSearchlbl1.setValue("Add Product");
		row1.appendCellChild(productSearchlbl1.rightAlign(),1);
		row1.appendCellChild(addproductSearch.getComponent(),3);
		
		availLbl.setValue("OnHand Qty");
		row1.appendCellChild(availLbl.rightAlign(),1);
		availLblValue.setValue("0.00");
		row1.appendCellChild(availLblValue,2);
		
		addbtn.setStyle("height: 33px");
		addbtn.setWidth("100px");
		addbtn.setLabel("Add");
		addbtn.setImage(ThemeManager.getThemeResource("images/Save24.png"));
		row1.appendCellChild(addbtn,2);
		addbtn.setVisible(true); 
		addbtn.setEnabled(false);
		addbtn.addEventListener(Events.ON_CLICK, this);
		
		
		parameterLayout2.setVisible(true);
		*/
		//grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.setStyle(" background:#ccffff");
		grpSelectionPanel.appendChild(selectionPanel);
		confirmPanel.setEnabled("Ok", true);
		/*
		String tooltiptext1="Enter move Document number & Press Here.";
		editbtn.setTooltiptext(tooltiptext1);
		editbtn.setStyle("height: 33px");
		editbtn.setWidth("100px");
		editbtn.setLabel("Edit");
		editbtn.setImage(ThemeManager.getThemeResource("images/Editor24.png"));
		editbtn.setVisible(true);
		
		confirmPanel.addButton(editbtn);
		
		String tooltiptextvoid="Select Order No & Void Here.";
		voidbtn.setTooltiptext(tooltiptextvoid);
		voidbtn.setStyle("height: 33px; position:absolute ;right:15%;");
		voidbtn.setImage(ThemeManager.getThemeResource("images/Delete24.png"));
		voidbtn.setVisible(true); 
		voidbtn.setEnabled(false);
		voidbtn.addEventListener(Events.ON_CLICK, this);
		confirmPanel.appendChild(voidbtn);
		*/
		createMainPanel();
		//findMFGOrder(false);
	}	//	createSelectionPanel
	Label productSearchlbl1 =new Label();
	private WSearchEditor addproductSearch = null;
	private Label availLbl = new Label();
	private Label availLblValue = new Label();
	
	private Label issueLbl = new Label();
	/**
	 * 	Get Array of BOM Products
	 *	@return products
	 */
	private int Dry_Fish_Plant_CTG_Org_ID=1000042;
	private KeyNamePair[] getWareHouses1(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" ORDER BY Value";
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	/**
	 * 	Get Array of getWareHouses
	 *	@return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId)
	{
		String sql = ""
			+"SELECT M_Warehouse_ID,name  FROM  M_Warehouse  " +
					"WHERE  AD_Org_ID="+orgId
					+" and M_warehouse_ID != "+ad_warehouse_id
					//+" and name like '%Main Store%'"
					+" ORDER BY Value";
		return DB.getKeyNamePairs(MRole.getDefault().addAccessSQL(
			sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	}	//	getWareHouses
	
	private KeyNamePair[] getWareHousesTo(String orgId)
	{
		boolean WHDate=false;
		int AD_User_ID = Env.getAD_User_ID(Env.getCtx());
		String sql1 = "select m_warehouse_id from T_ADwarehouse where ad_user_id="+AD_User_ID;
			PreparedStatement pstmt1 = null;
			ResultSet rs1 = null;
			try
			{
				pstmt1 = DB.prepareStatement(sql1, null);
				//pstmt1.setInt(1, org.getKey());
				rs1 = pstmt1.executeQuery();

				if (rs1.next())
				{
					WHDate=true;
					
				}
				rs1.close();
				pstmt1.close();

			}
			catch (SQLException ex)
			{
				log.log(Level.SEVERE, "getWarehouses", ex);
			}
			finally
			{
				DB.close(rs1, pstmt1);
				rs1 = null; pstmt1 = null;
			}
		//Rifat end
			
		String sql = ""
			+"SELECT w.M_Warehouse_ID,w.name  FROM  M_Warehouse w " ;
			if(WHDate) {
				sql=sql+" JOIN T_ADwarehouse t on (t.M_Warehouse_ID=w.M_Warehouse_ID AND t.AD_User_ID = "+AD_User_ID+" )";
			}
			sql=sql+
					" WHERE  w.AD_Org_ID="+orgId
					+" and w.M_warehouse_ID != "+ad_warehouse_id
					//+" and name like '%Main Store%'"
					+" ORDER BY w.Value";
		return DB.getKeyNamePairs(sql, true);
	}	//	getWareHouses

	/**************************************************************************
	 * 	Create Main Panel.
	 * 	Called when changing Product
	 */
	Checkbox cball = new Checkbox();
	private void findMFGOrder( boolean isActive){
		confirmPanel.setEnabled("Ok", false);
		if(mfgRow !=null)
		{
			mfgRow.getChildren().clear();
		}
		if(mfgRows !=null)
		{
			mfgRows.getChildren().clear();
		}
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}
		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		m_selectionList.clear();
		m_productList.clear();
		conSelectionList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		totalQtyMap.clear();
		givenProductList_hm.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		mfgListPanel.setStyle("width:40%; height:100%; top:15%; overflow:auto");
		mfgListPanel.appendChild(mfgLayout);
		grpSelectProd.appendChild(mfgListPanel);
		grpSelectProd.appendChild(productListPanel);
		productListPanel.setStyle("width:58%; height:60%;top:15%; right:1%; position:absolute; overflow:auto");
		productListPanel.appendChild(productLayout);
		mfgRow =mfgRows.newRow();
		//cball.setLabel("");
		//cball.setChecked(false);
		//cball.addEventListener(Events.ON_CHECK, this);
		//cball.setLabel("Select");
		Label cball = new Label("Select");
		cball.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(cball,1);
		Label hdr = new Label("Already Requested");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,1);
		
		hdr = new Label("MFG Plan No"); //hdr = new Label("Order No");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,2);
		
		hdr = new Label("MFG Product");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,3);
		
		hdr = new Label("MFG Plan Qty"); //hdr = new Label("Order No");
		hdr.setStyle("font-weight: bold;color:#666699");
		mfgRow.appendCellChild(hdr,1);
		
		hdr = new Label("MFG Batch No"); //hdr = new Label("Order No");
		hdr.setStyle("font-weight: bold;color:#666699");
		//mfgRow.appendCellChild(hdr,1);
		
		
		mfgOrderList=getMFGORderList();
		if(mfgOrderList.size()<1){
			//FDialog.error(m_WindowNo,  "Error", "Manufacturing order not found for this date.");
			//return;
		}
		
		mfgselectionList.clear();
		for (int i = 0; i < mfgOrderList.size(); i++)
		{
			Vector productLine=(Vector)mfgOrderList.get(i);
			mfgRow =mfgRows.newRow();
			
			Checkbox cb = new Checkbox();
			cb.setLabel("");
			cb.setChecked(false);
			cb.addEventListener(Events.ON_CHECK, this);
			
			mfgselectionList.add(cb);
			mfgRow.appendChild(cb);
			String product=String.valueOf(productLine.get(2));
			String batchno=String.valueOf(productLine.get(7));
			String prod=String.valueOf(productLine.get(6));
			if(prod.compareTo("Y")==0){
				mfgRow.appendCellChild(new Label("Yes"),1);
			}
			else{
				mfgRow.appendCellChild(new Label("No"),1);
			}
			String doc=String.valueOf(productLine.get(0));
			Label doclbl=new Label(doc);
			doclbl.setTooltiptext(product);
			mfgRow.appendCellChild(doclbl,2);

			String date=String.valueOf(productLine.get(1));
			mfgRow.appendCellChild(new Label(product),3);
			mfgRow.setTooltiptext(product);
			
			BigDecimal planQty = (BigDecimal) productLine.get(5);
			mfgRow.appendCellChild(new Label(""+planQty.setScale(2, BigDecimal.ROUND_FLOOR)),1);
			
			//mfgRow.appendCellChild(new Label(batchno),1);
		}
	}

	private ArrayList mfgOrderList = new ArrayList();
	
	public ArrayList getMFGORderList()
	{
		int loginWarHouse=Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		
		mfgOrderList.clear();
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		Timestamp DateTrxfrom = (Timestamp)mfgdateFieldfrom.getValue();
		DateTrxfrom.setHours(0);
		DateTrxfrom.setMinutes(0);
		DateTrxfrom.setNanos(0);
		DateTrxfrom.setSeconds(0);
		Date datefrom = new Date(DateTrxfrom.getTime());
		Timestamp DateTrxto = (Timestamp)mfgdateFieldTo.getValue();
		DateTrxto.setHours(0);
		DateTrxto.setMinutes(0);
		DateTrxto.setNanos(0);
		DateTrxto.setSeconds(0);
		Date dateto = new Date(DateTrxto.getTime());
		sql = new StringBuffer("");
		sql.append( "select  documentno,movementdate,product,m_product_id,qtyordered,(qtyordered-productionqty) as mainqty"
				+ ",batchdocumentno,M_Productionbatchline_id"
				+ " \n"
				+ " from\n"
				+ " (\n"
				+ " select pb.M_Productionbatch_id,pb.documentno,movementdate,M_Productionbatchline_id,pbl.m_product_id,\n"
				+ " (select value||'-'||name from m_product where m_product_id=pbl.m_product_id) as product,\n"
				+ " qtyordered,productionqty, coalesce(pbl.batchdocumentno,'') as batchdocumentno\n"
				+ " from M_Productionbatch pb \n"
				+ " join  M_Productionbatchline pbl on (pb.M_Productionbatch_id=pbl.M_Productionbatch_id) \n"
				+ " where pb.ad_org_ID="+AD_Org_ID+" and movementdate between '"+datefrom+"' and '"+dateto+"'\n"
				+ " and pbl.M_locator_ID in (select M_locator_ID from M_locator where m_warehouse_ID = "+loginWarHouse
										+ ")"
				+" and pbl.M_Productionbatch_ID = "+M_ProductionBatch_ID
				+ ") as p"
				+ " order by documentno");
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getString(1));
					line.add(rs.getDate(2));
					line.add(rs.getString(3));
					line.add(rs.getInt(4));
					line.add(rs.getBigDecimal(5));
					line.add(rs.getBigDecimal(6));
					line.add("N");
					line.add(rs.getString(7));
					line.add(rs.getInt(8));
					data.add(line);	
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return data;		
	
	}
	private void createMainPanel ()
	{
		log.config(": " + m_product);
		System.out.println("createmainpanel()");
		form.getChildren().clear();
		
		m_selectionList.clear();
		m_productList.clear();
		conSelectionList.clear();
		m_qtyList.clear();
		m_buttonGroups.clear();
		
		totalQtyMap.clear();
		givenProductList_hm.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		form.appendChild(grpSelectionPanel);
		form.appendChild(grpSelectProd);
		grpSelectProd.setStyle("height:65%; width:100%; overflow:auto");
		grpSelectProd.setWidth("100%");
		form.setBorder("normal");
		form.appendChild(confirmPanel);
		Caption title = new Caption("Select Product  ");
		grpSelectProd.getChildren().clear();
		
	}	//	createMainPanel

	
	Label hdrWHTo = new Label("Main Store Stock");
	private void displayhdr(){
		productRow =productRows.newRow();
		Label hdr = new Label("");
		hdr.setStyle("font-weight: bold;color:#666699");
		hdr = new Label("Select");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,1);
		hdr = new Label("SN");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,1);
		hdr = new Label("Category");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Request Item");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,5);
		hdr = new Label("Std Qty"); //Std / Alt (Required Qty)
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Floor Stock");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		hdr = new Label("Requested Qty");
		hdr.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdr,2);
		//hdr = new Label("Main Store Stock");
		hdr = new Label("Stock");
		if(ad_warehouse_id1 > 0) {
			 MWarehouse wh=new MWarehouse(Env.getCtx(),ad_warehouse_id1,null);
			 hdrWHTo = new Label(wh.getName()+" Stock");			
		}
		hdrWHTo.setStyle("font-weight: bold;color:#666699");
		productRow.appendCellChild(hdrWHTo,2);
		hdr = new Label("Request Quantity");
		productRow.appendCellChild(hdr,2);
		hdr.setStyle("font-weight: bold;color:#666699");
	}	
	
	HashMap mfgselectionMap=new HashMap();
	ArrayList conSelectionList= new ArrayList();
	
	public void findOrderBomProduct (boolean isReset){
		
		m_productList.clear();
		conSelectionList.clear();
		m_req_qty.clear();
		m_req_qty_final.clear();
		m_avalWHToQtyList.clear();
		if(productRows !=null)
		{
			productRows.getChildren().clear();
		}

		if(productRow !=null)
		{
			productRow.getChildren().clear();
		}
		for (int i = 0; i < mfgselectionList.size() && isReset; i++)
		{
			Checkbox cb=(Checkbox)mfgselectionList.get(i);
			if(cb.isChecked()){
				Vector productLine=(Vector)mfgOrderList.get(i);
				int pp_order_ID=(Integer)(productLine.get(3));
				int pp_orderbomline_ID=(Integer)(productLine.get(8));
				pline_ID= pp_orderbomline_ID;
				setBomProduct(pp_order_ID,pp_orderbomline_ID);
				
			}
		}
		displayhdr();
		Set entries = mfgselectionMap.entrySet();
		Iterator it = entries.iterator();
		int i=0;
		while (it.hasNext()) {
			i++;
			Map.Entry entry = (Map.Entry) it.next();
			int M_Product_ID=(Integer)(entry.getKey());
			BigDecimal lineQty=(BigDecimal)mfgselectionMap.get(M_Product_ID);
			lineQty=lineQty.setScale(5,BigDecimal.ROUND_FLOOR);

			productRow =productRows.newRow();
			
			Checkbox cb = new Checkbox();
			cb.addActionListener(this);
			productRow.appendCellChild(cb,1);
			conSelectionList.add(cb);
			
			boolean selected = true;
			Label label = new Label(""+i);
			productRow.appendCellChild(label,1);
			//	Add to List & display
			Textbox qty = new Textbox();
			BigDecimal aa=new BigDecimal(.0000000000009);
			aa=aa.multiply(Env.ONE);
			
			String qq=lineQty.toString();
			if(qq.contains("E-")){
				String[] parts=qq.split("E-");
				String part1 = parts[0]; 
				String part2 = parts[1];
			}
			qty.setValue(lineQty.toString());
			qty.setEnabled(selected);
			MProduct bproduct=new MProduct(Env.getCtx(),M_Product_ID,null);

			int bomID=MPPProductBOM.getBOMSearchKey(bproduct);
			MPPProductBOM bom=new MPPProductBOM(bproduct.getCtx(), bomID, bproduct.get_TrxName());
			MPPProductBOMLine[] bomLines = MPPProductBOMLineExt.getBOMLines(bom);
			String uom="";
			try {
				uom=bproduct.getC_UOM().getName();
			} catch (Exception e) 
			{
				e.printStackTrace();
			}
			
			Label productcat_label = new Label(bproduct.getM_Product_Category().getName());
			productRow.appendCellChild(productcat_label,2);
			
			Label productVal_label = new Label(bproduct.getValue()+"-"+bproduct.getName());
			Label productVal_Qty = new Label(lineQty.toString());
			productRow.appendCellChild(productVal_label,5);
			boolean isEnter=false;
			try{
				String Classification=bproduct.getClassification();//Added 1 jun rifat for chicken processing some special  product show if bom avl
				if( Classification.compareTo("Show")==0){
					isEnter=true;
				}
			}
			catch (Exception e) 
			{
				// TODO: handle exception
			}
			{
				m_productList.add (new Integer(M_Product_ID));
				productRow.appendCellChild(productVal_Qty.rightAlign(),2);
				BigDecimal product_Qty_Inhand= product_Qty_Inhand(M_Product_ID);
				product_Qty_Inhand=product_Qty_Inhand.setScale(5, BigDecimal.ROUND_CEILING); //3
				Label product_Qty_inhand =new Label(product_Qty_Inhand.toString());
				productRow.appendCellChild(product_Qty_inhand.rightAlign(),2);
				
				BigDecimal alreadyReqQty = product_Qty_reqhand(M_Product_ID,pline_ID);
				alreadyReqQty = alreadyReqQty.setScale(5, BigDecimal.ROUND_CEILING);
				Label product_Qty_RMStoreinhand2 =new Label(alreadyReqQty.toString());
				productRow.appendCellChild(product_Qty_RMStoreinhand2.rightAlign(),2);
				
				BigDecimal product_Qty_RMStoreInhand= product_Qty_RMStoreInhand(M_Product_ID);
				product_Qty_RMStoreInhand=product_Qty_RMStoreInhand.setScale(5, BigDecimal.ROUND_CEILING); //5
				Label product_Qty_RMStoreinhand =new Label(product_Qty_RMStoreInhand.toString());
				productRow.appendCellChild(product_Qty_RMStoreinhand.rightAlign(),2);
				m_avalWHToQtyList.add(product_Qty_RMStoreinhand);
				
				/*
				Boolean sku_error=false;
				BigDecimal sku_Qty=Env.ZERO;
				String sku=bproduct.getSKU();
				BigDecimal qty_multiply=Env.ZERO;
				try{
					sku_Qty =new BigDecimal(sku);
				}
				catch (Exception e){
					sku_error=true;
					
				}
					BigDecimal issue_need=lineQty.subtract(product_Qty_Inhand);
					try{
						issue_need=issue_need.divide(sku_Qty, 0);
						label = new Label(""+sku_Qty+" "+uom);
						productRow.appendCellChild(label,2);
					}
					catch (Exception e){
						issue_need=Env.ONE;	
					}
					qty_multiply=issue_need.setScale(0, BigDecimal.ROUND_CEILING);
					qty_multiply=qty_multiply.multiply(sku_Qty);
					System.out.println("");
					*/
				//	BigDecimal issue_need=lineQty.subtract(product_Qty_Inhand);
					BigDecimal issue_need=lineQty;
					productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity, "");
					productReqAmt.addValueChangeListener(this);
					/*
					if(qty_multiply.compareTo(Env.ZERO)!=1)
						qty_multiply=Env.ZERO;
						
					productReqAmt.setValue(qty_multiply);
					m_req_qty.add(qty_multiply);
					*/
					productReqAmt.setValue(issue_need);
					m_req_qty.add(issue_need);
					m_req_qty_final.add(productReqAmt);
					productReqAmt.setReadWrite(false);
					productRow.appendCellChild(productReqAmt.getComponent(),2);
					confirmPanel.setEnabled("Ok", true);
				}
		}
	

	}
	
	public void setBomProduct (int pp_order_ID, int pp_orderbomline_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		Boolean isAlternateBOM=false;
		sql = new StringBuffer("");
		sql.append("select bl.m_product_ID, round(pp.qtyordered*qtybom,6) as qty\n"
				+ " from M_ProductionBatchLine pp  \n"
				+ " join pp_Product_BOM bom on (pp.m_product_ID=bom.m_product_ID)    \n"
				+ " join PP_Product_BOMLine bl on (bom.pp_Product_BOM_ID=bl.pp_Product_BOM_ID)    \n"
				+ " join m_product p on (bl.m_product_ID=p.m_product_ID)   \n"
				+ " where pp.M_Product_id="+pp_order_ID+"\n"
				+ "  and pp.M_ProductionBatchLine_ID = "+pp_orderbomline_ID
				+ " and bl.componenttype='CO' "
				+ " Order by p.value "
				);
		try
		{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					isAlternateBOM=true;
					if(!mfgselectionMap.containsKey(rs.getInt(1)))
					{
						mfgselectionMap.put(rs.getInt(1), rs.getBigDecimal(2));
					}
					else{
						BigDecimal preQty=(BigDecimal)mfgselectionMap.get(rs.getInt(1));
						mfgselectionMap.put(rs.getInt(1),preQty.add(rs.getBigDecimal(2)));
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		
		if(!isAlternateBOM){
			sql = new StringBuffer("");
			sql.append(" select bl.m_product_ID,round(pp.qtyordered*qtybom,6) from T_PP_Order pp  "+
					" join PP_Product_BOM bom on (bom.m_product_ID=pp.m_product_ID)    "+
					" join  PP_Product_BOMLine bl on (bom.PP_Product_BOM_ID=bl.PP_Product_BOM_ID)  "+  
					" join m_product p on (bl.m_product_ID=p.m_product_ID and isbom='N')   "+
					" where pp.t_PP_Order_ID="+pp_order_ID+
					" Order by p.value "
					);
			try
			{
					PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
					ResultSet rs = pstmt.executeQuery();
					BigDecimal shortageQty=Env.ZERO;
					while (rs.next())
					{
						isAlternateBOM=true;
						if(!mfgselectionMap.containsKey(rs.getInt(1)))
						{
							mfgselectionMap.put(rs.getInt(1), rs.getBigDecimal(2));
						}
						else{
							BigDecimal preQty=(BigDecimal)mfgselectionMap.get(rs.getInt(1));
							mfgselectionMap.put(rs.getInt(1),preQty.add(rs.getBigDecimal(2)));
						}
					}
				rs.close();
				pstmt.close();
			}
			catch (SQLException e)
			{
				log.log(Level.SEVERE, sql.toString(), e);
			}
		}
	}
	
	public BigDecimal product_Qty_Inhand (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT round(coalesce(sum(s.qtyonhand ) ,0),5)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
				" AND l.m_warehouse_id="+ad_warehouse_id
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}
	
	public BigDecimal product_Qty_reqhand (int M_Product_ID , int pline_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT round(coalesce(sum(s.MovementQty ) ,0),5)  AS QtyAvailable  " +
				" FROM  T_requisitionLine s " +
				" WHERE s.isactive ='Y'    and s.M_Product_ID = " +M_Product_ID+
				" AND s.M_ProductionBatchLine_ID="+pline_ID
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}
	
	public BigDecimal product_Qty_RMStoreInhand (int M_Product_ID){
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append("SELECT round(coalesce(sum(s.qtyonhand ) ,0),5)  AS QtyAvailable  " +
				" FROM  m_warehouse w " +
				" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) " +
				" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID+
				" AND w.AD_Client_ID=  " +AD_Client_ID+
				" AND s.M_Product_ID = " +M_Product_ID+
				" AND l.m_warehouse_id="+ad_warehouse_id1
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return cQty;
	}
	/**
	 * 	Get Array of getLocators
	 *	@return locators
	 */
	public void getLocator(int ad_wareh_id){

		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		sql = new StringBuffer("");
		sql.append(""
				+"SELECT M_Locator_ID,Value  FROM  M_Locator  " +
				" WHERE  M_Warehouse_ID="+ad_wareh_id
				+" ORDER BY Value"
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					M_Locator_ID=rs.getInt(1);
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
	}
	
	
	/**************************************************************************
	 *	Action Listener
	 *  @param e event
	 */
	private GridWindow m_mWindow = null;
	public void onEvent (Event e) throws Exception
	{
		log.config(e.getName());
		Object source = e.getTarget();
		if (source instanceof Checkbox || source instanceof Radio)
		{
			cmd_selection (source);
			enableOK();
		}	//	JCheckBox or JRadioButton
		else if (source == srcbtn)
		{
			createMainPanel();
			findMFGOrder(true);
		}
		else if(source == MFGNoField) {
			M_ProductionBatch_ID=0;
			
			ListItem listitem = MFGNoField.getSelectedItem();
			KeyNamePair accountFieldKeyNamePair = null;
			Object accountFieldvalue = null;
			if (listitem != null) {
				accountFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				accountFieldvalue = accountFieldKeyNamePair.getKey();
				M_ProductionBatch_ID = Integer.valueOf(accountFieldvalue + "").intValue();			
			}
			findMFGOrder(true);
		}
		else if(source == MFGBatchNoField) {
			batchNo = "";
			
			ListItem listitem = MFGBatchNoField.getSelectedItem();
			KeyNamePair accountFieldKeyNamePair = null;
			Object accountFieldvalue = null;
			if (listitem != null) {
				accountFieldKeyNamePair = (KeyNamePair) listitem.getValue();
				accountFieldvalue = accountFieldKeyNamePair.getKey();
				batchNo = ""+(accountFieldKeyNamePair.getName().split("_")[0]) ;			
			}
			
			MFGNoField.removeAllItems();
			M_ProductionBatch_ID=0;
			
			if(batchNo != null) {
				
				KeyNamePair[] keyNamePair = getMFGOrders(batchNo);
				for (int i = 0; i < keyNamePair.length; i++) {
					MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
			}
			findMFGOrder(true);
			
		}
	/*	else if (source == voidbtn)
		{
			String T_Reqist="0";
			int select=0;
			boolean isFound=false;
			for (int countloop = 0; countloop < mfgselectionList.size(); countloop++)
				if (isSelectionSelected(mfgselectionList.get(countloop)))
				{
					Vector productLie1=(Vector)mfgOrderList.get(countloop);
					String T_Requisition_id=String.valueOf(productLie1.get(0));
					if(select==0){
						T_Reqist=""+T_Requisition_id+"";
						select=1;
					}
					else{
						T_Reqist=T_Reqist+"\n"+T_Requisition_id+"";
					}
					isFound=true;
					String prod=String.valueOf(productLie1.get(3));
					if(prod.compareTo("Y")==0){
						FDialog.error(m_WindowNo,  "Error", "Already Requested Order should not Voided.\nOrderNO: "+T_Requisition_id);
						return;
					}
				}
			if(!isFound){
				FDialog.error(m_WindowNo,  "Error", "No Orderno selected for Void");
				return;
			}
				 try {
						FDialog.ask(m_WindowNo, form,"void Confirmation", "Order no:\n"+T_Reqist, new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										try 
										{
											voidMovement();
										} 
										catch (Exception e) {
										}
									}
							}
						});
					} catch (Exception e1) {
					}
		}
		else if (source == addbtn)
		{
			if(add_M_Product_ID<1){
				FDialog.error(m_WindowNo,  "Error"," Add Product Not Found");
				return;
			}
			
			MProduct bproduct=new MProduct(Env.getCtx(),add_M_Product_ID,null);
			boolean isEnter=false;
			try{
				String Classification=bproduct.getClassification();//Added 1 jun rifat for chicken processing some special  product show if bom avl
				if( Classification.compareTo("Show")==0){
					isEnter=true;
				}
			}
			catch (Exception e1) 
			{
				// TODO: handle exception
			}
			boolean isContener=false;
			if(bproduct.isBOM()){
				try{
					String VersionNo=bproduct.getVersionNo();//Added for container product
					if( VersionNo.compareTo("2")==0){
						isContener=true;
					}
				}
				catch (Exception e1) 
				{
					// TODO: handle exception
				}
			}
			if(!isContener)
				if(bproduct.isBOM() && !isEnter){
					FDialog.error(m_WindowNo,  "Error", bproduct.getValue()+" BOM Product Not allow.");
					return;
				}
			if(!mfgselectionMap.containsKey(add_M_Product_ID))
			{
				mfgselectionMap.put(add_M_Product_ID, Env.ZERO);
			}
			add_M_Product_ID=0;
			findOrderBomProduct(false);
			addproductSearch.setValue(null);
			availLblValue.setValue("0.00");
			addbtn.setEnabled(false);
		}
		else if (source == editbtn)
		{
			WWIPtoMainStoreReqEdit WwIPtoMainStoreReqEdit =new WWIPtoMainStoreReqEdit(m_mWindow,m_WindowNo,AD_Org_ID);
		}
		*/
		else if (source == wareHouseField1)
		{			
			ListItem listitemWareHouse = wareHouseField1.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue=null;
		//	dispose();
			if (listitemWareHouse != null)
			{
				ad_warehouse_id=ad_warehouse_id;
				wareHouseFieldKeyNamePair = (KeyNamePair)listitemWareHouse.getValue();
				wareHouseFieldvalue= wareHouseFieldKeyNamePair.getKey();
				ad_warehouse_id1=Integer.valueOf( wareHouseFieldvalue+"").intValue();
			}
			hdrWHTo.setValue(" Stock");	
			if(ad_warehouse_id1 > 0) {
				 MWarehouse wh=new MWarehouse(Env.getCtx(),ad_warehouse_id1,null);
				 hdrWHTo.setValue(wh.getName()+" Stock");	
				 
				 for (int i=0; i< m_productList.size(); i++) {
					 int p_id = (Integer) m_productList.get(i);
					 Label whtoaval = (Label) m_avalWHToQtyList.get(i);
					 
					 BigDecimal product_Qty_RMStoreInhand= product_Qty_RMStoreInhand(p_id);
					 product_Qty_RMStoreInhand=product_Qty_RMStoreInhand.setScale(3, BigDecimal.ROUND_CEILING);
					 whtoaval.setValue(""+product_Qty_RMStoreInhand); 
					 
				 }				
			}
		}
		else if (confirmPanel.getButton("Ok").equals(e.getTarget()))
		{
			cmd_check();
		}
		else if (confirmPanel.getButton("Cancel").equals(e.getTarget()))
		{
			  SessionManager.getAppDesktop().closeActiveWindow();
		}
	}	//	actionPerformed

	boolean isCommit=true;
/*
	private void voidMovement(){
		try
		{
			Timestamp DateTrx = (Timestamp)dateField.getValue();
			String isPeriodOpen=isPeriodOpen();
			int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
			isCommit=true;
			MMovement mMovement =null;
			boolean isProcessed=false;
			boolean isMovementCreated=false;
			BigDecimal TotalQty=Env.ZERO;
			BigDecimal TotalMovementQty=Env.ZERO;
			String productName="";
			MProduct product1=null;
			int C_DocType_ID=0;
			int M_Movement_ID=0;
			int mMovementLine_LineNo=0;
			try{
				trx = null;
				trx = Trx.get(Trx.createTrxName(trxName), true);		      	
		      	trx.start();			
				
		      	if (trx.isActive()) {
					set_TrxName(trx.getTrxName());
		      	}
		      	else { // Transaction is not active
		      		info=info+ "<font color=red>Error :Transaction: "
							+ get_TrxName()
							+ " is unable to Active.Please try again after 5 Minutes.</font>";
					if (trx != null){
						trx.close();
						set_TrxName(null);
					}
					FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
					return;
				}
				if(trx.isActive())
			     {	
					if(isCommit){
						for (int countloop = 0; countloop < mfgselectionList.size() && isCommit; countloop++)
							if (isSelectionSelected(mfgselectionList.get(countloop)))
							{
								Vector productLie1=(Vector)mfgOrderList.get(countloop);
								int T_PP_Order_ID=(Integer)(productLie1.get(4));
								
								X_T_PP_Order T_PP_Order  = new X_T_PP_Order (Env.getCtx(), T_PP_Order_ID, get_TrxName());
								T_PP_Order.setDocStatus(T_PP_Order.DOCSTATUS_Voided);
								if(!T_PP_Order.save()){
									isCommit=false;
									info=info+"\n<font color=red size=3>Error : request :"+T_PP_Order.getDocumentNo()+ "(Line Not Saved) Not Voided.\n"+"" +
									"\n Please Contact System Admin\n";
								}
							}				
					}
					if(isCommit){
						trx.commit();
					}
					else
					{
						try
						{
							isCommit=false;
							trx.rollback();
							System.out.println("Error");
							isSave=false;
							FDialog.error(m_WindowNo, "Error","Document not saved when Voided."+info);
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
					}
					
			     }
			  }//try
				catch (Exception e)
			   {
					isMovementCreated=false;
				    System.out.println("Internal Product Movement run process exception%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%%% "+e.getMessage());
					isSave=false;
					System.out.println("Excep"+e.getMessage());
					try
					{
						trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
					System.out.println("Transaction has rollbacked");
					//No Production order created
					info="<br><font color=red>Error: Document Not Saved. Please try again.</font>";
			   }
			   finally{
				   if(isCommit==false){
					   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
				   }
				   else{
					   FDialog.info(m_WindowNo, form, "Document Voided successfully.");
					   SessionManager.getAppDesktop().closeActiveWindow();
				   }
				   if(trx != null) 
					   trx.close();
				   trx=null;
			   }
			}
		catch (Exception e1) 
		{
			e1.printStackTrace();
		}
	}*/
	/**
	 * check all data
	 * @throws Exception 
	 *	
	 */
	String ref_no="";
	int pline_ID=0;
	private void cmd_check() throws Exception{

		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo,  "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		Timestamp prevDay = new Timestamp( (new Timestamp(System.currentTimeMillis())).getTime() - (1000 * 60 * 60 * 24));
		DateTrx=Util.removeTime(DateTrx);
		prevDay=Util.removeTime(prevDay);
		if(DateTrx.before(prevDay)) {
			FDialog.error(m_WindowNo,  "Error", "Request date isn't correct");
			isEntered=false;
			return ;
		}
		
		Object orgFieldValue = orgField.getValue();
		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}
		
		if(M_Locator_ID <= 0)
		{
			FDialog.error(m_WindowNo,  "Error", "Locator Not found.");
			return;
		}
		if(ad_warehouse_id<1){
			FDialog.error(m_WindowNo,  "Error", " Warehouse For Found");
			return;
		}
		if(ad_warehouse_id1<1){
			FDialog.error(m_WindowNo,  "Error", " Requisition To Warehouse For Found");
			return;
		}
		MWarehouse whfrom=new MWarehouse(Env.getCtx(),ad_warehouse_id,null);

		String descriptn="";
		descriptn= (String)description.getValue();
		if(m_productList.size()!=0){
			
			for(int i=0;i<m_productList.size();i++){
				MProduct bproductl=new MProduct(Env.getCtx(),m_productList.get(i),null);
				
				if(!isSelectionSelected(conSelectionList.get(i)))
					continue;
				
				MProduct bproduct=new MProduct(Env.getCtx(),m_productList.get(i),null);
				boolean isavl=check_avala_product(m_productList.get(i),m_req_qty.get(i));
				if(m_req_qty.get(i).compareTo(Env.ZERO)==-1){
					FDialog.error(m_WindowNo,  "Error", "Negative Qty not allow . <br> Product Name: "+bproduct);
					return;
				}
				if(isavl==false){
					
					MWarehouse wh=new MWarehouse(Env.getCtx(),ad_warehouse_id1,null);
					FDialog.error(m_WindowNo,  "Error", "Not sufficient Product in "+wh.getName()+" Store. "
							+ "<br> Product Name: ("+bproduct.getValue()+") "+bproduct.getName());
					return;
				}
			}
			System.out.println("");
		
			BigDecimal totalQty=Env.ZERO;
			String givenProductList_msg=""
					+ ""+whfrom.getName()
					+ "<br><table border='1'>" +
					"<tr tr BGCOLOR='#87AFC7'><td><font size=2>Code</font></td><td><font size=2>Product Name</font></td><td><font size=2>Qty</font></td></tr>";
			try 
			{
				for(int i=0;i<m_productList.size();i++)
				{
					if(m_req_qty.get(i).compareTo(Env.ZERO)!=1)
						continue;
					
					if(!isSelectionSelected(conSelectionList.get(i)))
						continue;
					
					int mProdId=m_productList.get(i);
					MProduct prod=new MProduct(Env.getCtx(),mProdId,null);
					String prodValue=prod.getValue();
					String prodName=prod.getName();
					totalQty=totalQty.add(m_req_qty.get(i));
					givenProductList_msg=givenProductList_msg+"<tr><td><font size=2>"+prodValue+"</font></td><td><font size=2>"+prodName+"</font></td><td><font size=2>"+m_req_qty.get(i)+"</font></td></tr>";
				}
				givenProductList_msg=givenProductList_msg+"<tr BGCOLOR='#4E9258'><td colspan=2><font size=2>Total:</font></td><td><font size=3>"+totalQty+"</font></td></tr>";
				givenProductList_msg=givenProductList_msg+"</table>";
			}
			catch (Exception e11) 
			{
				e11.printStackTrace();
				System.out.println("e11"+e11.getMessage());
			}
			if(totalQty.compareTo(Env.ZERO)!=1){
				FDialog.error(m_WindowNo,  "Error", "Total Qty zero not allow .");
				return;
			}
			
			
			///=============
			int cnt =0;
			ref_no="";
			pline_ID=0;
			for (int i = 0; i < mfgselectionList.size() ; i++)
			{
				Checkbox cb=(Checkbox)mfgselectionList.get(i);
				if(cb.isChecked()){
					Vector productLine=(Vector)mfgOrderList.get(i);
					int pp_order_ID=(Integer)(productLine.get(3));
					int pp_orderbomline_ID=(Integer)(productLine.get(8));
					pline_ID= pp_orderbomline_ID;
					
					if(ref_no.length() > 1) {
						ref_no = ref_no+","+pp_orderbomline_ID;
						
					}else {
						ref_no = ""+pp_orderbomline_ID;
					}
					cnt++;
				}
			}	
			
			if(cnt > 1) {
				FDialog.error(m_WindowNo,  "Error", "Select one mfg product to proceed.");
				return;
			}
			//===================
			
			try {
				FDialog.ask(m_WindowNo, form,"Request Confirmation !!", ""+givenProductList_msg, new Callback<Boolean>() {
					
					@Override
					public void onCallback(Boolean result) 
					{
							if(result)
							{
								try 
								{
									save_request();
								} 
								catch (Exception e) {
								}
							}
					}
				});
			} catch (Exception e) {
			}
		} 
		else{
			FDialog.error(m_WindowNo, "Error", "No BOMLine found.");
			return;
		}
		
		}
	
	private Boolean check_avala_product(int m_pro_ID,BigDecimal qty){
		
		Boolean is_Ok=false;
		if(qty.compareTo(Env.ZERO)==0){
			return true;
		}
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		BigDecimal cQty=Env.ZERO;
		StringBuffer sql = new StringBuffer("");
		
		sql = new StringBuffer("");
		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable "
					+" FROM  m_warehouse w "
					+" JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "
					+" JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID) "
					+" WHERE s.qtyonhand>0 and w.AD_Org_ID="  +AD_Org_ID
					+" AND w.AD_Client_ID=" + AD_Client_ID
					+" AND s.M_Product_ID =" +m_pro_ID
					+" AND l.m_warehouse_id="+ ad_warehouse_id1
					+" and s.M_AttributeSetInstance_ID is not null"
					+" group by s.M_Product_ID" 
				);

		System.out.println("sql.toString()$$$$$$$$$$$$::"+sql.toString());
		log.fine("InvSQL=" + sql.toString());
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				BigDecimal shortageQty=Env.ZERO;
				while (rs.next())
				{
					cQty=rs.getBigDecimal(1);
						if((cQty.compareTo(Env.ZERO)>-1)&&(cQty.compareTo(qty)>-1)){
							is_Ok=true;
					}
				}
			rs.close();
			pstmt.close();
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return is_Ok;
	}	
	
	/**
	 * 	Enable/disable OK on selection
	 *	
	 */
	private void enableOK()
	{
		boolean OK = m_product != null;
		if (OK)
		{
			Object orgFieldValue = orgField.getValue();
			ListItem listitemLocator = locatorField.getSelectedItem();
			Object locatorFieldvalue =null;
			KeyNamePair locatorFieldKeyNamePair = null;
			if (listitemLocator != null)
			{
				locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
				locatorFieldvalue= locatorFieldKeyNamePair.getKey();
			}
			 OK=true;
		}
		confirmPanel.setEnabled("Ok", true);
	}

	
	/**
	 * 	Enable/disable qty based on selection
	 *	@param source JCheckBox or JRadioButton
	 */
	
	private void cmd_selection (Object source)
	{
		if(source == cball){
			boolean selected = cball.isChecked();
			for (int i = 0; i < mfgselectionList.size(); i++)
			{
				Checkbox cb=(Checkbox)mfgselectionList.get(i);
				cb.setSelected(selected);
			}
			mfgselectionMap.clear();
			findOrderBomProduct(true);
		}
		for (int i = 0; i < mfgselectionList.size(); i++)
		{
			if (source == mfgselectionList.get(i))
			{
				
				if(isSelectionSelected(source)) {
					boolean isalreadySelecetd = false;
					
					for (int j = 0; j< mfgselectionList.size(); j++)
					{
						Checkbox cb = (Checkbox)mfgselectionList.get(j);
						if(cb.isSelected() && j != i) {
							isalreadySelecetd= true;
							break;
						}
					}
					
					if(isalreadySelecetd) {
						Checkbox cb = (Checkbox)source;
						cb.setSelected(false);
						FDialog.error(m_WindowNo,  "Error", "Another Record Selected");
						return;
					}else {
						voidbtn.setEnabled(true);
						mfgselectionMap.clear();
						findOrderBomProduct(true);
						return;
					}			
				}else {
				
					voidbtn.setEnabled(true);
					mfgselectionMap.clear();
					findOrderBomProduct(true);
					return;					
				}
			}
		}
		
		if(conSelectionList.contains(source)) {
			
			int loc = conSelectionList.indexOf(source);
			WNumberEditor qtybox = (WNumberEditor)m_req_qty_final.get(loc);
			qtybox.setReadWrite(isSelectionSelected(source));
			
		}
		
		log.log(Level.SEVERE, "not found - " + source);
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
	}	//	isSelected


	String mMovemenDocumentNo = "";
	
	
	private void save_request () throws Exception
	{
		mMovemenDocumentNo = "";
		Timestamp now = new Timestamp(System.currentTimeMillis()); 
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		String isPeriodOpen=isPeriodOpen();
		if(isPeriodOpen!=null && !isPeriodOpen.equals(""))
		{
			isPeriodOpen="Period is not opened yet,Can not continue. <br>"+isPeriodOpen;
			FDialog.error(m_WindowNo, "Error", isPeriodOpen);
			isEntered=false;
			return ;
		}
		Object orgFieldValue = orgField.getValue();
		ListItem listitemLocator = locatorField.getSelectedItem();
		Object locatorFieldvalue =null;
		KeyNamePair locatorFieldKeyNamePair = null;
		if (listitemLocator != null)
		{
			locatorFieldKeyNamePair = (KeyNamePair)listitemLocator.getValue();
			locatorFieldvalue= locatorFieldKeyNamePair.getKey();
		}
		
		if(m_productList.size()==0){
			FDialog.error(m_WindowNo,  "Error", "No BOMLine found.");
			return;
		}
		if(m_productList.size()!=0){
			for(int i=0;i<m_productList.size();i++){
				MProduct bproductl=new MProduct(Env.getCtx(),m_productList.get(i),null);
				
				if(!isSelectionSelected(conSelectionList.get(i)))
					continue;
				
				boolean isavl=check_avala_product(m_productList.get(i),m_req_qty.get(i));
				if(isavl==false){
					MProduct bproduct=new MProduct(Env.getCtx(),m_productList.get(i),null);
					FDialog.error(m_WindowNo,  "Error", "Not sufficient Product in Inventory. <br> Product Name: "+bproduct);
					return;
				}
			}
		}
		if(ad_warehouse_id<1){
			FDialog.error(m_WindowNo,  "Error", " Warehouse For Found");
			return;
		}
		if(ad_warehouse_id1<1){
			FDialog.error(m_WindowNo,  "Error", " Requisition To Warehouse For Found");
			return;
		}
		
		MWarehouse whfrom=new MWarehouse(Env.getCtx(),ad_warehouse_id,null);

		//===============================Save=============================
		X_T_Requisition requisition =null;
		boolean isMovementCreated=false;
		boolean isMovementUpdated=true;
		BigDecimal TotalQty=Env.ZERO;
		BigDecimal TotalMovementQty=Env.ZERO;
		String productName="";
		MProduct product1=null;
		int C_DocType_ID=0;
		int M_Movement_ID=0;
		int requisitionLine_LineNo=0;
		boolean isCommit=true;
		info="";
		try{
			/*
			trx=null;
	      	trx = Trx.get(Trx.createTrxName(trxName), true);
	      	trx.getConnection().setTransactionIsolation(trx.getConnection().TRANSACTION_SERIALIZABLE);
	      	trx.getConnection().setAutoCommit(false);
	      	sp1=trx.setSavepoint("sp1");
	      	*/
			trx = null;
			trx = Trx.get(Trx.createTrxName(trxName), true);		      	
	      	trx.start();
	      	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "+ get_TrxName()+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
		  	if (trx.isActive()) {
				set_TrxName(trx.getTrxName());
	      	}
	      	else { // Transaction is not active
	      		info=info+ "<font color=red>Error :Transaction: "
						+ get_TrxName()
						+ " is unable to Active.Please try again after 5 Minutes.</font>";
				if (trx != null){
					trx.close();
					set_TrxName(null);
				}
				FDialog.info(m_WindowNo, form, info+"<br>"+"Order Not Save");
				return;
			}
			
			if(trx.isActive())
		     {	AD_Org_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
			    set_TrxName(trx.getTrxName());
			    String descriptn="";
			    descriptn= (String)description.getValue();
				requisition = new X_T_Requisition (Env.getCtx(), 0,get_TrxName());
				requisition.setDescription("Requisition for Production."+" "+descriptn);
				requisition.setMovementDate(DateTrx);
				requisition.setAD_Org_ID(AD_Org_ID);
				requisition.setM_Warehouse_ID(ad_warehouse_id1);
				requisition.setM_WarehouseTo_ID(ad_warehouse_id);
				requisition.setRecord_Type("Requisition/Move");
				requisition.setDocStatus(requisition.DOCSTATUS_Drafted);
				requisition.setReferenceNo(ref_no);
				requisition.setM_ProductionBatch_ID(M_ProductionBatch_ID);
				
				boolean isSaverequisition=requisition.save();
				if(!isSaverequisition)
				{
					info=info+"Movement not saved";
					isMovementCreated=false;
					isCommit=false;
				}
				else
				{
					M_Movement_ID=requisition.get_ID();
					Movement_docNO="[Request No: "+requisition.getDocumentNo()+"] \n";
					isMovementCreated=true;
					mMovemenDocumentNo=requisition.getDocumentNo();
				}
				if(isMovementCreated==true && isCommit){
					BigDecimal MovementQty=Env.ZERO;
					for(int i=0;i<m_productList.size();i++){
						if(m_req_qty.get(i).compareTo(Env.ZERO)<1){
							continue;
						}
						
						if(!isSelectionSelected(conSelectionList.get(i)))
							continue;
						
						BigDecimal neededqty=m_req_qty.get(i);
						X_T_RequisitionLine requisitionLine=null;	
						requisitionLine=new X_T_RequisitionLine (Env.getCtx(), 0,get_TrxName());
						requisitionLine.setT_Requisition_ID(requisition.get_ID());
						requisitionLine.setM_Product_ID(m_productList.get(i));
						requisitionLine.setMovementQty(neededqty);
						requisitionLine.setAD_Org_ID(AD_Org_ID);
						requisitionLine.setM_ProductionBatchLine_ID(pline_ID);
						
						//requisitionLine.set
						boolean isSaverequisitionLine=requisitionLine.save();
						if(!isSaverequisitionLine)
						{	
							isCommit=false;
							isMovementCreated=false;
							info=info+"MovementLine not saved.product_ID: "+m_productList.get(i);
						}
					}
					if(isCommit){
						requisition.setDocumentNo("W"+requisition.getDocumentNo());
						isSaverequisition=requisition.save();
						if(!isSaverequisition)
						{
							info=info+"Movement not saved";
							isMovementCreated=false;
							isCommit=false;
						}
						else
						{
							M_Movement_ID=requisition.get_ID();
							Movement_docNO="[Request No: "+requisition.getDocumentNo()+"] \n";
							isMovementCreated=true;
							mMovemenDocumentNo=requisition.getDocumentNo();
						}
					}
					
				/*	String OrderNo="";
					for (int i = 0; i < mfgselectionList.size() && isCommit; i++)
					{
						Checkbox cb=(Checkbox)mfgselectionList.get(i);
						if(cb.isChecked()){
							Vector productLine=(Vector)mfgOrderList.get(i);
							int pp_order_ID=(Integer)(productLine.get(4));
							X_T_PP_Order pporder = new X_T_PP_Order(Env.getCtx(), pp_order_ID, get_TrxName());
							pporder.setIsSelected(true);
							if(!pporder.save())
							{	
								isCommit=false;
								info=info+"T_MFG Order not Update.MFG Order_ID: "+pp_order_ID;
							}
							//===Ayesha for getting OrderNo email
							else {
								String doc=String.valueOf(productLine.get(0));
								OrderNo=OrderNo+doc+",";
							}
							//end
						}
					}
					*/
					if(isMovementCreated==true && isMovementUpdated==true && isCommit!=false)
					{
						trx.commit();						
					}
					else
					{
						try
						{
							trx.rollback();
						}
						catch(Exception e1)
						{
							System.out.println("trx Rollback Excep"+e1.getMessage());
						}
						info=info+"Transaction has rollbacked";
					}
				}
				else 
				{ 	   // Transaction is not active
				   try
					{
					   trx.rollback();
					}
					catch(Exception e1)
					{
						System.out.println("trx Rollback Excep"+e1.getMessage());
					}
				}	
		     }
			 else 
			 { // Transaction is not active
				isCommit=false;
				System.out.println("Transaction has rollbacked");
				info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
				System.out.println("Error :Transaction: "+get_TrxName()+ " is unable to Active.Please try again.");
				isSave = false;
				info=info+"<font color=red>Error :Transaction: "+get_TrxName()+" is unable to Active.Please try again.</font>";
			}	
		}//try
		catch (Exception e)
		{
			isCommit=false;
			isMovementCreated=false;
			isSave=false;
			System.out.println("Excep"+e.getMessage());
			try
			{
				trx.rollback();
			}
			catch(Exception e1)
			{
				System.out.println("trx Rollback Excep"+e1.getMessage());
			}
			System.out.println("Transaction has rollbacked");
			info=info+"<br><font color=red>Error: Document Not Saved. Please try again.</font>";
	   }
		   finally
		   {
			   if(isMovementCreated==false || isMovementUpdated==false || isCommit==false){
				   FDialog.error(m_WindowNo,  "Error", "Request not Save.Please try again. <br> "+info);
			   }
			   else{
				   FDialog.info(m_WindowNo,  form, "Request Save successfully.<br> Document NO: "+Movement_docNO);
				   SessionManager.getAppDesktop().closeActiveWindow();
				   
				   int doc_ID= requisition.getT_Requisition_ID();
				   try {
						FDialog.ask(m_WindowNo, form,"Do you want to print MFG Requisition ? <br>", new Callback<Boolean>() {
							
							@Override
							public void onCallback(Boolean result) 
							{
									if(result)
									{
										//printReport(doc_ID, "InternalStoreRequisition_Form_v1");
										printReport(doc_ID, "MFG Requisition");
									}
									
									clearall();
									
							}

							
						});
					} catch (Exception e2) {
					}
			   }
			   if(trx != null) 
				   trx.close();
			   trx=null;
		   }
	}	
	
	
	private void clearall() {
		
		findMFGOrder(true);
	}
	
	/*
	public ArrayList getProductFifoAttribute(int m_pro_ID)
	{
		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID=Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1="";
		ArrayList data=new ArrayList();
		data.clear();
		sql = new StringBuffer("");
		sql.append( "SELECT s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate, " +
				" coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " +
				" FROM  m_warehouse w"
				+ " JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID)"
				+ " JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" +
				" JOIN M_AttributeSetInstance asi ON (s.M_AttributeSetInstance_ID=asi.M_AttributeSetInstance_ID) " +
				" WHERE s.qtyonhand>0 and w.AD_Org_ID= " +AD_Org_ID +
				" AND w.AD_Client_ID= " +AD_Client_ID +
				" AND s.M_Product_ID =" +m_pro_ID +
				" AND l.m_warehouse_id=" +ad_warehouse_id1 +
				" and asi.M_AttributeSetInstance_ID!=0 " +
				" group by s.M_Locator_ID,asi.M_AttributeSetInstance_ID,asi.guaranteedate   " +
				" order by asi.guaranteedate");
		log.fine("InvSQL=" + sql.toString());
		Boolean conf=false;
			try
			{
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next())
				{
					if((rs.getBigDecimal(4)).compareTo(Env.ZERO)==1){
					Vector<Object> line = new Vector<Object>();
					
					line.add(rs.getInt(1));
					line.add(rs.getInt(2));
					line.add(rs.getDate(3));
					line.add(rs.getBigDecimal(4));
					System.out.println("request Product----------------------"+line);
					data.add(line);	
					}
				}
			DB.close(rs, pstmt);
		}
		catch (SQLException e)
		{
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return data;		
	}
*/
	/**************************************************************************
	 *  Property Listener
	 *  @param e event
	 */
	int add_M_Product_ID=0;
	public void valueChange (ValueChangeEvent e)
	{
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source=e.getSource();
		if (source == mfgdateFieldfrom) 
		{
			if (mfgdateFieldfrom.getValue() != null)
			{
				datefrom_select=(Timestamp)mfgdateFieldfrom.getValue();
				//findMFGOrder(true);
				
				batchNo="";
				MFGBatchNoField.removeAllItems();
				KeyNamePair[] keyNamePair = getMFGOrdersBatch();
				for (int i = 0; i < keyNamePair.length; i++) {
					MFGBatchNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				
				MFGNoField.removeAllItems();
				M_ProductionBatch_ID=0;
				
				if(batchNo != null) {
					
					keyNamePair = getMFGOrders(batchNo);
					for (int i = 0; i < keyNamePair.length; i++) {
						MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}
		else if (source == mfgdateFieldTo) 
		{
			if (mfgdateFieldTo.getValue() != null)
			{
				dateto_select=(Timestamp)mfgdateFieldTo.getValue();;
				//findMFGOrder(true);
				batchNo="";
				MFGBatchNoField.removeAllItems();
				KeyNamePair[] keyNamePair = getMFGOrdersBatch();
				for (int i = 0; i < keyNamePair.length; i++) {
					MFGBatchNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
				}
				
				MFGNoField.removeAllItems();
				M_ProductionBatch_ID=0;
				
				if(batchNo != null) {
					
					keyNamePair = getMFGOrders(batchNo);
					for (int i = 0; i < keyNamePair.length; i++) {
						MFGNoField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
					}
				}
			}
		}
		if (value == null)
		{
			AD_Org_ID=0;
		}
		else
		{	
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
	
			if((""+name).equals("M_Locator_ID"))
			{
				M_Locator_ID=Integer.parseInt((""+value));
			}
			
			if((""+name).equals("productReqAmt"))
			{
				BigDecimal enter_qty =(BigDecimal)value;
				//if(enter_qty.compareTo(Env.ZERO)!=-1){
					Object of = e.getSource();
					for(int i=0;i<m_req_qty_final.size();i++){
						Object off= m_req_qty_final.get(i);
						if(off.equals(of)){
							m_req_qty.remove(i);
							m_req_qty.add(i, enter_qty);
							System.out.println("");
						}
					}
				//}
				if(enter_qty.compareTo(Env.ZERO)!=-1){}
				else{
					//productReqAmt = new WNumberEditor("productReqAmt", false, false, true, DisplayType.Quantity, "");
					//productReqAmt.setValue(Env.ZERO);
					
					
					FDialog.error(m_WindowNo,  "Error", "Negative Quantity not allow");
				
				}
			}
			
			if (name.equals("M_Product_ID"))
			{

				addbtn.setEnabled(false);
				add_M_Product_ID=0;
				avlQty=Env.ZERO;
				if(value !=null)
				{
					addproductSearch.setValue(value);
					add_M_Product_ID= ((Integer)value).intValue();
					
					if(mfgselectionMap.containsKey(add_M_Product_ID))
					{
						FDialog.error(m_WindowNo,  "Error","This Product  Already in BOM List");
						add_M_Product_ID=0;
						addproductSearch.setValue(null);
						availLblValue.setValue("0.00");
						addbtn.setEnabled(false);
						//addproductSearch.getComponent().getTextbox().setFocus(true);
						return;
					}

					avlQty=product_Qty_Inhand(add_M_Product_ID);
					availLblValue.setValue(""+avlQty);
					addbtn.setEnabled(true);
				}
			}
			
			if(source ==dateField) {
				Timestamp DateTrx = (Timestamp)dateField.getValue();
				Timestamp prevDay = new Timestamp( (new Timestamp(System.currentTimeMillis())).getTime() - (1000 * 60 * 60 * 24));
				DateTrx=Util.removeTime(DateTrx);
				prevDay=Util.removeTime(prevDay);
				if(DateTrx.before(prevDay)) {
					dateField.setValue(new Timestamp(System.currentTimeMillis()));
					FDialog.error(m_WindowNo,  "Error", "Request date isn't correct");
					return ;
				}
			}			
		}
	}   //  vetoableChange

	int m_M_Product_ID=0;
	BigDecimal avlQty=Env.ZERO;
	ArrayList extraproduct=new ArrayList();
	private String isPeriodOpen() //throws Exception
	{
		String isPeriodOpen="";
		Timestamp DateTrx = (Timestamp)dateField.getValue();
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement))
		{
			isPeriodOpen = "Error : PeriodClosed ";
			
		}
		return isPeriodOpen;
	}
	
	  /*
	 * @date 17 June 09
	 */
	public int getStatusID()
	{
		return statusID;
	}
	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;

	public boolean printpicklist(X_T_Requisition requisition) {
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ " FROM AD_Process "
				+ " WHERE Name='InternalStoreRequisition_Form_v1' ";

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				m_Name = rs.getString(1);
				m_AD_Process_ID = rs.getInt(6);
			}
			DB.close(rs, pstmt);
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
			para = new MPInstancePara(Env.getCtx(), instance.getAD_PInstance_ID(), 0);
			para.setParameterName("T_Requisition_ID");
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
		m_pi.setRecord_ID(requisition.getT_Requisition_ID());
		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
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
	@Override
	public ADForm getForm() {
		// TODO Auto-generated method stub
		return form;
	}
	
	
	//==Added by Ayesha for email
	public void sendMailToUser(X_T_Requisition requisition, String OrderNo)
	{
		int AD_Client_ID=Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		int user_id=0;
		int mailText_ID=0;
		PO	m_po= null;
		String sql = "select usr.emailto_ID " + 
				" from t_userassignmentproduction usr " + 
				" join t_requesttype req on(usr.t_requesttype_ID = req.t_requesttype_ID) " + 
				" where req.requestlist ='RMRequestToMainStore' and usr.emailto_ID>0 "
				+ " and usr.isActive ='Y' ";
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try
		{
			pstmt = DB.prepareStatement(sql, get_TrxName());
			rs = pstmt.executeQuery();
			while (rs.next())
			{
				user_id = rs.getInt(1);
				
				MUser to = new MUser(Env.getCtx(), user_id, get_TrxName());
				//String Subject = " Waiting For Approval "+ ": " + getDocumentNo();
				if (to.isNotificationEMail()) {
					MClient client = MClient.get(Env.getCtx(),AD_Client_ID );
					if(mailText_ID==0)
						mailText_ID=getMailTemplate("RMRequestToMainStore",client.getAD_Client_ID());
					
					if(mailText_ID > 0) {
						
						MWarehouse warehouse = new MWarehouse(Env.getCtx(), requisition.getM_WarehouseTo_ID(),get_TrxName());
						m_po = warehouse;
						MMailText mailtext = new MMailText(Env.getCtx(),mailText_ID,null);
						mailtext.setPO(m_po);
						String subject = mailtext.getMailHeader();			
						String message = mailtext.getMailText(true);
						
						message = Env.parseVariable(message, m_po, to.get_TrxName(), true);
						
						
						String sendmessage = "RM/PM Request No: "+requisition.getDocumentNo()+" received for Order: "+OrderNo+" "+message+"\n-----\n" ;
						
						String tomail = to.getEMail();
			
						boolean isSendEmail=client.sendEMail(tomail, subject, sendmessage, null);
						
					}
					
				}
			}
			rs.close();
			pstmt.close();
			pstmt = null;
		}
		catch (SQLException e)
		{
			throw new DBException(e, sql);
		}
		finally
		{
			DB.close(rs, pstmt);
			rs = null; pstmt = null;
		}

	}
	
	public int getMailTemplate (String name, int client_ID)
	{
		int mailtext_id=0;
	
		String sql =   " Select R_MailText_ID "
				+ " from  R_MailText "
				+ " where 	AD_Client_ID="+client_ID
				+ " and lower(name) = '"+name.toLowerCase()+"'"
				+ " and isActive='Y' "
				;		

		try {
			PreparedStatement pstmt = DB.prepareStatement(sql,null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				mailtext_id = rs.getInt(1);
			}

			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql, e);
		}
		
		return mailtext_id;
	}
	
	public boolean printReport(int  doc_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID "
				+ " FROM AD_Process "
				+ " WHERE Name='"+reportname+"'";;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			// pstmt.setInt(1, m_AD_Process_ID);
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
			para.setParameterName("T_Requisition_ID");
			para.setP_Number(doc_ID);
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
		m_pi.setRecord_ID(doc_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo,
				"AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(ctx, m_pi, trx1);
		trx1.commit();
		trx1.close();

		return true;
	} // init
	
	private KeyNamePair[] getMFGOrders(String batchNo) {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = null;
		
		Timestamp DateTrxfrom = (Timestamp)mfgdateFieldfrom.getValue();
		DateTrxfrom.setHours(0);
		DateTrxfrom.setMinutes(0);
		DateTrxfrom.setNanos(0);
		DateTrxfrom.setSeconds(0);
		Date datefrom = new Date(DateTrxfrom.getTime());
		Timestamp DateTrxto = (Timestamp)mfgdateFieldTo.getValue();
		DateTrxto.setHours(0);
		DateTrxto.setMinutes(0);
		DateTrxto.setNanos(0);
		DateTrxto.setSeconds(0);
		Date dateto = new Date(DateTrxto.getTime());
		
		sql = "select distinct p.m_productionbatch_ID ,pdoc.documentno || '-' || coalesce(mfgno,'No Batch') as doc\n"
				+ "from(\n"
				+ "select pbl.m_productionbatch_ID,pbl.m_productionbatchLine_id,pbl.m_product_id, pbl.batchdocumentno as mfgno,p.name as product,pbl.qtyordered,pbl.productionqty,(pbl.qtyordered-pbl.productionqty) as raminqty\n"
				+ "from m_productionbatchline pbl\n"
				+ "join m_product p on(pbl.m_product_id=p.m_product_id)\n"
				+ "where pbl.isactive ='Y'  and pbl.batchdocumentno is not null"
				+ " and pbl.batchdocumentno ='"+batchNo+"' "
				+ " and pbl.IsComplete ='N' \n"
				+ " and pbl.M_locator_ID in (select M_locator_ID from M_locator where m_warehouse_ID = "+loginWarHouse
				+ ")"
				+ ") as p \n"
				+ "join m_productionbatch pdoc on(pdoc.m_productionbatch_ID = p.m_productionbatch_ID)\n"
				+" and pdoc.movementdate between '"+datefrom+"' and '"+dateto+"'\n"
				+ "where raminqty>0\n"
				+ "order by doc ";
		System.out.println("getMFGOrders::sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getMFGOrders.
	
	private KeyNamePair[] getMFGOrdersBatch() {
		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		int loginWarHouse = Env.getContextAsInt(Env.getCtx(), "#M_Warehouse_ID");
		String sql = null;
		
		Timestamp DateTrxfrom = (Timestamp)mfgdateFieldfrom.getValue();
		DateTrxfrom.setHours(0);
		DateTrxfrom.setMinutes(0);
		DateTrxfrom.setNanos(0);
		DateTrxfrom.setSeconds(0);
		Date datefrom = new Date(DateTrxfrom.getTime());
		Timestamp DateTrxto = (Timestamp)mfgdateFieldTo.getValue();
		DateTrxto.setHours(0);
		DateTrxto.setMinutes(0);
		DateTrxto.setNanos(0);
		DateTrxto.setSeconds(0);
		Date dateto = new Date(DateTrxto.getTime());
		
				
		sql = "select distinct pdoc.m_productionbatch_ID , mfgno\n"
				+ "from(\n"
				+ "select pbl.m_productionbatch_ID,pbl.m_productionbatchLine_id,pbl.m_product_id, "
				+ " pbl.batchdocumentno||'_'||p.value||'_'||p.name  as mfgno,p.name as product,pbl.qtyordered,pbl.productionqty,(pbl.qtyordered-pbl.productionqty) as raminqty\n"
				+ "from m_productionbatchline pbl\n"
				+ "join m_product p on(pbl.m_product_id=p.m_product_id)\n"
				+ "where pbl.isactive ='Y'  and pbl.batchdocumentno is not null"
				+ " and pbl.IsComplete ='N' \n"
				+ " and pbl.M_locator_ID in (select M_locator_ID from M_locator where m_warehouse_ID = "+loginWarHouse
				+ ")"
				+ ") as p \n"
				+ "join m_productionbatch pdoc on(pdoc.m_productionbatch_ID = p.m_productionbatch_ID)\n"
				+ "where raminqty>0\n"
				+" and pdoc.movementdate between '"+datefrom+"' and '"+dateto+"'\n"
				+ "order by mfgno ";
		System.out.println("getMFGOrders::sql" + sql);
		return DB.getKeyNamePairs(sql, true);
	} // getMFGOrders.
	//end Ayesha
	
}