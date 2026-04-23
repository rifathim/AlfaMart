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

/************************************************************************
 * 																		*
 * @work- This form is for creating summary requisition .               *
 *                                                                      *	
 * 								                                        *
 * 																		*
 * @author Shusmita Nahid										        *
 * 																		*
 * @Sysnova Information Systems Limited									*
 *  																	*
 * @version v 1.0      02-06-2018								        *
 ***********************************************************************/

package org.sysnova.webui.apps.form;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.*;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Vector;
import java.util.logging.Level;

import org.adempiere.report.jasper.ReportStarter;
import org.adempiere.util.Callback;
import org.adempiere.webui.AdempiereWebUI;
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
import org.adempiere.webui.editor.WNumberEditor;
import org.adempiere.webui.editor.WTableDirEditor;
import org.adempiere.webui.event.ValueChangeEvent;
import org.adempiere.webui.event.ValueChangeListener;
import org.adempiere.webui.panel.ADForm;
import org.adempiere.webui.panel.CustomForm;
import org.adempiere.webui.panel.IFormController;
import org.adempiere.webui.process.WProcessInfo;
import org.adempiere.webui.session.SessionManager;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.adempiere.webui.window.FDialog;
import org.compiere.model.Lookup;
import org.compiere.model.MActivity;
import org.compiere.model.MAttachment;
import org.compiere.model.MAttachmentEntry;
import org.compiere.model.MCharge;
import org.compiere.model.MDocType;
import org.compiere.model.MElementValue;
import org.compiere.model.MLocator;
import org.compiere.model.MLookup;
import org.compiere.model.MLookupFactory;
import org.compiere.model.MOrg;
import org.compiere.model.MPInstance;
import org.compiere.model.MPInstancePara;
import org.compiere.model.MPeriod;
import org.compiere.model.MProduct;
import org.compiere.model.MRefList;
import org.compiere.model.MRole;
import org.compiere.model.MUOM;
import org.compiere.model.MUser;
import org.compiere.process.ProcessInfo;
import org.compiere.util.CLogger;
import org.compiere.util.DB;
import org.compiere.util.DisplayType;
import org.compiere.util.Env;
import org.compiere.util.KeyNamePair;
import org.compiere.util.Msg;
import org.compiere.util.Trx;
import org.compiere.util.Util;
import org.compiere.util.ValueNamePair;
import org.compiere.wf.MWFProcess;
import org.compiere.wf.MWorkflow;
import org.sysnova.general.model.GeneralQueryCode;
import org.sysnova.model.MRequisitionExt;
import org.sysnova.model.MRequisitionLineExt;
import org.zkoss.util.media.Media;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zk.ui.event.InputEvent;
import org.zkoss.zk.ui.event.UploadEvent;
import org.zkoss.zul.Caption;
import org.zkoss.zul.Groupbox;
import org.zkoss.zul.Radio;

public class WRequisitionFormv2 extends CustomViewFormFactory
		implements IFormController, EventListener, ValueChangeListener {
	private static final long serialVersionUID = 1L;
	private CustomForm form = new CustomForm();
	int m_WindowNo = form.getWindowNo();

	public ADForm getForm() {
		return form;
	}

	/** Logger */
	private static CLogger log = CLogger.getCLogger(WRequisitionFormv2.class);
	private ConfirmPanel confirmPanel = new ConfirmPanel(true);
	private Groupbox grpSelectionPanel = new Groupbox();
	Panel parameterPanel = new Panel();

	String versionNo = "v 1.1.1 2011/03/21";
	private VerticalBox selectionPanel = new VerticalBox();
	int AD_User_ID = 0;
	KeyNamePair[] BPList;
	Row LeaveColRow = null;

	private Groupbox grpSelectProd = new Groupbox();
	Panel EmpListPanel = new Panel();

	Grid productLayout = new Grid();
	Rows productRows = productLayout.newRows();
	Row productRow = null;

	Panel assignedEmpListPanel = new Panel();

	Grid assignedEmpLayout = new Grid();
	Rows assignedEmpRows = assignedEmpLayout.newRows();
	Row assignedEmpRow = null;

	private ArrayList m_selectionList = new ArrayList();

	ArrayList m_reqUOMList = new ArrayList();
	ArrayList m_reqProdList = new ArrayList();
	ArrayList m_reqQtyList = new ArrayList();
	ArrayList m_reqChargeList = new ArrayList();

	private String info = "";

	Trx trx = null;

	Label dateDocLabel = new Label("Document Date");
	private WDateEditor dateDocField = new WDateEditor("dateDoc", true, false, true, null);

	Label dateRequiredLabel = new Label("Date Required");
	private WDateEditor dateRequiredField = new WDateEditor("dateRequired", true, false, true, null);

	private Label orgLabel = new Label("Organization");
	private WTableDirEditor orgField;
	private Label orgFieldLabel = new Label("");

	private Label wareHouseLabel = new Label("Warehouse");
	private Listbox wareHouseField = new Listbox();

	private Label typeLabel = new Label("Type");
	private Listbox docTypeField = new Listbox();
	int c_doctype_id = 0;

	private Label uomLabel = new Label("UOM");
	private Label uomField = new Label();
	int C_UOM_ID = 0;

	private Label prodLabel = new Label("Product");
//	private WSearchEditor productSearch = null;
	int M_Product_ID = 0;

	private Label priceListLabel = new Label("Price List");
	private Listbox priceListField = new Listbox();
	int M_PriceList_ID = 0;

//	private Label qtyLabel = new Label("Requisition Qty");
//	private WNumberEditor qtyField =  new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");

	private Textbox descriptn = new Textbox();
	private Label Desc = new Label("Description");

	private Textbox copyReqField = new Textbox();
	private Label copyReqLabel = new Label("Copy From Req");

	private int AD_Org_ID = 0;
	int m_Warehouse_ID = 0;
	int m_priceList_ID = 0;

	// ================== Added by Shusmita on 20-10-2019 ================

	private Label priorityLabel = new Label("Priority");
	private Listbox priorityField = new Listbox();
	int priority_ID = 0;

	// ================ End by Shusmita ==============

	// =====================Added by ayesha
	private Label EnteredAmt = new Label();
	private WNumberEditor productEnteredAmt = new WNumberEditor();
	ArrayList m_rateList = new ArrayList();

	private Label total = new Label("Total Amount");
	private Label totField = new Label();

	// ----end

	// ===Added by Shusmita on 2021-02-08====
	private Label functionLabel = new Label("Department");
	private Listbox functionField = new Listbox();
	int function_ID = 0;

	private Label locationLabel = new Label("Location");
	private Listbox locationField = new Listbox();
	int location_ID = 0;

	private Label priceLabel = new Label("Price");
	private Label priceField = new Label("");

	DecimalFormat df = new DecimalFormat("#,###.00");
	private Button addProductbtn = new Button("Add Product");

	// ArrayList m_rateList = new ArrayList();
	ArrayList m_ratetotalList = new ArrayList();

	int record_ID = 0;

	private Label loginUserLabel = new Label("User");
	private Label loginUserNameLabel = new Label("");
	// int loginUser_ID=0;

	private WTableDirEditor productSearch = null;

	private Label AmountLabel = new Label("Amount");
	private WNumberEditor AmountField = new WNumberEditor("Amount", false, false, true, DisplayType.Amount, "");

	private Label stpriceLabel = new Label("Rate");
	private WNumberEditor stpriceField = new WNumberEditor("priceField", false, false, true, DisplayType.Amount, "");
	BigDecimal stprice = new BigDecimal(0.0);

	private Label qtyLabel = new Label("Qty");
	private WNumberEditor qtyField = new WNumberEditor("qtyField", false, false, true, DisplayType.Quantity, "");

	private Label avlQtyLabel = new Label("Available Qty");
	private Label avlQtyField = new Label();

	Label activityLabel1 = new Label("Cost Center");
	private Listbox activityField1 = new Listbox();
	int Segment_ID = 0;

	Label activityLabel2 = new Label("Activity");
	private Listbox activityField2 = new Listbox();
	int C_Activity2_ID = 0;

	Label dateRequiredLabel1 = new Label("Date Required (Line)");
	private WDateEditor dateRequiredField1 = new WDateEditor("dateRequired1", true, false, true, null);

	private Textbox descriptnline = new Textbox();
	private Label Descline = new Label("Specification");

	private int C_Charge_ID = 0;
	private Label chargeLabel = new Label("Charge");
	WTableDirEditor chargeField = null;

	private Groupbox grpProductPanel = new Groupbox();
	Panel productListPanel = new Panel();

	private Label checkClbl = new Label("Charge");
	private Checkbox isCharge = new Checkbox();

	ArrayList m_descriptionList = new ArrayList();
	ArrayList m_segmentList = new ArrayList();
	ArrayList functionList = new ArrayList();
	ArrayList daterequiredList = new ArrayList();
	ArrayList totalAmountList = new ArrayList();

	ArrayList savelist = new ArrayList();

	private Label TotalLabel = new Label("Total");
	private Label TotalrateField = new Label();
	private Label TotalQtyField = new Label();
	private Label TotalAmtField = new Label();

	private Groupbox grpTotal = new Groupbox();
	Panel TotalListPanel = new Panel();

	Grid TotalLayout = new Grid();
	Rows TotalRows = TotalLayout.newRows();
	Row TotalRow = null;
	BigDecimal totalrate = Env.ZERO;
	BigDecimal totalAmt = Env.ZERO;
	BigDecimal totalQty = Env.ZERO;
	// =======
	private MAttachment m_attachment = null;
	ArrayList attachmentlist = new ArrayList();
	private Button bFile = new Button();

	//
	private Label parentCategoryTypeLabel = new Label("Parent Category*");
	private WTableDirEditor parentCategoryTypeField = null;
	int parent_M_Product_Category_ID = 0; // 10000004
	//
	private Label subCategoryTypeLabel = new Label("Category"); // new Label("Sub-Category");
	private WTableDirEditor subCategoryTypeField = null;
	int sub_M_Product_Category_ID = 0;
	//
	int selected_M_Product_Category_ID = 0;
	//

	public WRequisitionFormv2() {

		// TODO Auto-generated method stub
		Env.setContext(Env.getCtx(), m_WindowNo, "", "");
		try {
			confirmPanel = new ConfirmPanel(true);
			dynParameter();
			createSelectionPanel();
			form.appendChild(grpSelectionPanel);
			grpSelectionPanel.setStyle("height:17%;width:100%; left:0%; top:0%; overflow:auto; position:absolute;"); // background:#FAF0E6;

			grpProductPanel.setStyle("height:10%;width:100%; left:0%; top:17%; overflow:auto; position:absolute;"); // background:#FAF0E6;
			form.appendChild(grpProductPanel);

			Caption caption = new Caption("Requisition Line"); // List
			grpSelectProd.appendChild(caption);
			grpSelectProd.setVisible(true);
			grpSelectProd.setStyle("height:55%;overflow:auto;top:27%;position:absolute;width:100%");
			form.appendChild(grpSelectProd);

			grpTotal.setStyle("height:10%;overflow:auto;position:absolute;width:99%;top:83%;");
			form.appendChild(grpTotal);

			confirmPanel.setStyle("height:10%;width:94%;top:93%;left:0%;position:absolute");
			form.appendChild(confirmPanel);
			form.setBorder("normal");

		} catch (Exception e) {
			log.log(Level.SEVERE, "", e);
		}
	}

	GeneralQueryCode gq = null;
	int AD_Column_ID = 0;
	int ref_ID = 0;

	private void dynParameter() throws Exception {
		Properties ctx = Env.getCtx();
		gq = new GeneralQueryCode();

		AD_Org_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Org_ID");
		AD_User_ID = Env.getAD_User_ID(Env.getCtx());

		MLookup orgL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 0, 2163, DisplayType.TableDir);
		orgField = new WTableDirEditor("AD_Org_ID", false, false, true, orgL);
		orgField.addValueChangeListener(this);

		AD_Column_ID = gq.getColumnID("M_Product", "M_Product_ID");
		ref_ID = gq.getReference("M_Product"); // 173
		Env.setContext(Env.getCtx(), m_WindowNo, "M_Product_Category_Slct", 0);

		String ValidationCode = " M_Product.isActive = 'Y' "
				+ " and (case when @M_Product_Category_Slct@ > 0 then M_Product.M_Product_Category_ID = @M_Product_Category_Slct@ else true end)  ";
		MLookup pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_ID", ref_ID, false, ValidationCode);
		productSearch = new WTableDirEditor("M_Product_ID", true, false, true, pp);
		productSearch.addValueChangeListener(this);
		productSearch.getComponent().addEventListener(Events.ON_CHANGING, this);
		productSearch.getComponent().setAutocomplete(false);
		productSearch.getComponent().setIconSclass("z-icon-search");
		//
		AD_Column_ID = gq.getColumnID("M_Product_Category", "M_Product_Category_ID");
		ref_ID = 0; // gq.getReference("M_Product_Category"); // 173
//		ValidationCode = " M_Product_Category.isActive = 'Y' " + " and ((exists (select 1 from M_Product_Category mpc "
//				+ "	 where mpc.M_Product_Category_Parent_ID = M_Product_Category.M_Product_Category_ID ))"
//				+ "  or  coalesce(M_Product_Category.,0) = 0 " + " )" + "  ";
//		pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
//				Env.getLanguage(Env.getCtx()), "M_Product_Category_ID", ref_ID, false, ValidationCode);
//		parentCategoryTypeField = new WTableDirEditor("M_Product_Category_ID", true, false, true, pp);
//		parentCategoryTypeField.addValueChangeListener(this);
//		parentCategoryTypeField.getComponent().addEventListener(Events.ON_CHANGING, this);
//		parentCategoryTypeField.getComponent().setAutocomplete(false);
//		parentCategoryTypeField.getComponent().setIconSclass("z-icon-search");
		//
//		ValidationCode = " M_Product_Category.isActive = 'Y' " + " and exists (select 1 from M_Product_Category mpc"
//				+ "	 where mpc.M_Product_Category_Parent_ID =1000004" //@parent_M_Product_Category_ID@ " non-merchandise
//				+ " and  mpc.M_Product_Category_ID = M_Product_Category.M_Product_Category_ID ) ";

		ValidationCode = "M_Product_Category.IsActive = 'Y' " 			
				+ "AND EXISTS ( "
				+ "    SELECT 1 FROM M_Product_Category p "
				+ "    WHERE p.M_Product_Category_ID = M_Product_Category.M_Product_Category_Parent_ID "
				+ "    AND LOWER(p.Name) LIKE 'non-merchandise%' " + "    AND p.IsActive = 'Y'" + ")"
						+ ""
						+ "";

//		pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
//				Env.getLanguage(Env.getCtx()), "M_Product_Category_ID", 0, false, ValidationCode);
//		subCategoryTypeField = new WTableDirEditor("M_Product_Category_ID", true, false, true, pp);
		MLookup subCategoryLookup = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_Category_ID", ref_ID, false, ValidationCode);
		subCategoryTypeField = new WTableDirEditor("M_Product_Category_ID", true, false, true, subCategoryLookup);
		subCategoryTypeField.addValueChangeListener(this);
		subCategoryTypeField.getComponent().addEventListener(Events.ON_CHANGING, this);
		subCategoryTypeField.getComponent().setAutocomplete(false);
		subCategoryTypeField.getComponent().setIconSclass("z-icon-search");
		subCategoryTypeField.actionRefresh();
		// 2025-10-13

		ValidationCode = "M_Product_Category.IsActive = 'Y' " + "AND M_Product_Category.M_Product_Category_ID = ( "
				+ "   SELECT M_Product_Category_Parent_ID " + "   FROM M_Product_Category "
				+ "   WHERE M_Product_Category_ID = @sub_M_Product_Category_ID@ " + ")";

		pp = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "M_Product_Category_ID", ref_ID, false, ValidationCode);
		parentCategoryTypeField = new WTableDirEditor("M_Product_Category_ID", true, false, true, pp);
		parentCategoryTypeField.addValueChangeListener(this);
		parentCategoryTypeField.getComponent().addEventListener(Events.ON_CHANGING, this);
		parentCategoryTypeField.getComponent().setAutocomplete(false);
		parentCategoryTypeField.getComponent().setIconSclass("z-icon-search");

		MLookup chargeL = MLookupFactory.get(Env.getCtx(), m_WindowNo, 3333, DisplayType.Table,
				Env.getLanguage(Env.getCtx()), "C_Charge_ID", 200, false, "");
		chargeField = new WTableDirEditor("C_Charge_ID", true, false, true, chargeL);
		chargeField.addValueChangeListener(this);
	}

	private void createSelectionPanel() {
		Caption caption = new Caption("Requisition");

		Rows rows = null;
		Row row1 = null;
		Grid parameterLayout = new Grid();

		grpSelectionPanel.appendChild(parameterPanel);
		parameterPanel.setVisible(true);
		parameterLayout.setHeight("100%");
		parameterLayout.setHeight("100%");

		parameterPanel.appendChild(parameterLayout);
		parameterLayout.setVisible(true);
		rows = parameterLayout.newRows();
		row1 = rows.newRow();
		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");

//		row1.appendCellChild(orgLabel, 1);
//		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
//		row1.appendCellChild(orgField.getComponent(), 2);
//		orgField.setReadWrite(false);
//		orgField.setValue(AD_Org_ID);
//		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");
//
//		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
//		orgFieldLabel.setValue(org.getName());
//		// row1.appendCellChild(orgFieldLabel,2);

		KeyNamePair[] docTypeKeyNamePair = getDocType();
		docTypeField.setRows(1);
		docTypeField.setMold("select");
		docTypeField.setName("type");
		for (int i = 0; i < docTypeKeyNamePair.length; i++) {
			docTypeField.appendItem(docTypeKeyNamePair[i].getName(), docTypeKeyNamePair[i]);
			if (docTypeKeyNamePair != null && docTypeKeyNamePair.length == 2) {
				if (docTypeKeyNamePair[i].getKey() != -1 && c_doctype_id <= 0) {
					docTypeField.setSelectedIndex(1);
					c_doctype_id = docTypeKeyNamePair[i].getKey();
				}
			}
		}
		row1.appendCellChild(typeLabel, 1);
		typeLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(docTypeField, 3);
		docTypeField.addEventListener(Events.ON_SELECT, this);
		ZKUpdateUtil.setWidth(docTypeField, "100%");

		row1.appendCellChild(orgLabel, 1);
		orgLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(orgField.getComponent(), 3);
		// orgField.setReadWrite(false);
		orgField.setValue(AD_Org_ID);
		ZKUpdateUtil.setWidth(orgField.getComponent(), "100%");

		MOrg org = new MOrg(Env.getCtx(), AD_Org_ID, null);
		orgFieldLabel.setValue(org.getName());
		// row1.appendCellChild(orgFieldLabel,2);

//		row1.appendCellChild(locationLabel, 1);
//		locationLabel.setStyle("font-weight:bold;color: #FB2C36");
//		locationField.setRows(1);
//		locationField.setMold("select");
//		locationField.setName("type");
//		KeyNamePair[] locationKeyNamePair = getLocation();
//		locationField.setRows(1);
//		locationField.setMold("select");
//		// locationField.setWidth("98%");
//		ZKUpdateUtil.setWidth(locationField, "100%");
//		for (int i = 0; i < locationKeyNamePair.length; i++) {
//			locationField.appendItem(locationKeyNamePair[i].getName(), locationKeyNamePair[i]);
//		}
//		locationField.setEnabled(true);
//		locationField.addActionListener(this);
//		row1.appendCellChild(locationField, 2);

		// locatorField
		KeyNamePair[] wareHouseKeyNamePair = getWareHouses("" + AD_Org_ID);
		wareHouseField.setRows(1);
		wareHouseField.setMold("select");
		wareHouseField.setName("selectionWarehouse");
		// wareHouseField.setWidth("98%");
		ZKUpdateUtil.setWidth(wareHouseField, "100%");
		for (int i = 0; i < wareHouseKeyNamePair.length; i++) {
			wareHouseField.appendItem(wareHouseKeyNamePair[i].getName(), wareHouseKeyNamePair[i]);
			if (wareHouseKeyNamePair != null && wareHouseKeyNamePair.length == 2) {
				if (wareHouseKeyNamePair[i].getKey() != -1) {
					wareHouseField.setSelectedIndex(1);
					m_Warehouse_ID = wareHouseKeyNamePair[i].getKey();
				}
			}
		}
		// wareHouseField.setEnabled(false);
		//row1.appendCellChild(wareHouseLabel, 1);
		wareHouseLabel.setStyle("font-weight:bold;color: #FB2C36");
		//row1.appendCellChild(wareHouseField, 2);
		wareHouseField.addEventListener(Events.ON_SELECT, this);

		row1.appendCellChild(loginUserLabel, 1);
		loginUserLabel.setStyle("font-weight:bold");
		row1.appendCellChild(loginUserNameLabel, 3);
		if (AD_User_ID == 0) {
			loginUserNameLabel.setValue("System");
		}
		if (AD_User_ID > 0) {
			MUser usr = new MUser(Env.getCtx(), AD_User_ID, null);
			loginUserNameLabel.setValue("" + usr.getName());
		}
		loginUserLabel.setStyle("font-weight:bold;");
		// loginUserNameLabel.setStyle("font-weight:bold;");

		// row1.appendCellChild(copyReqLabel,1);
		copyReqLabel.setStyle("font-weight:bold");
		// row1.appendCellChild(copyReqField,2);
		copyReqField.addEventListener(Events.ON_CHANGE, this);
		copyReqField.addEventListener(Events.ON_OK, this);

		// row1= rows.newRow();
		row1.setStyle("border-width:0.1px;background-color : #F0F8FF");// #E6E6FA

		// row1.appendCellChild(priceListLabel,1);
		priceListLabel.setStyle("font-weight:bold");
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setName("type");
		KeyNamePair[] priceListKeyNamePair = getPriceList();
		priceListField.setRows(1);
		priceListField.setMold("select");
		priceListField.setWidth("98%");

		for (int i = 0; i < priceListKeyNamePair.length; i++) {
			priceListField.appendItem(priceListKeyNamePair[i].getName(), priceListKeyNamePair[i]);
			if (priceListKeyNamePair[i].getKey() != -1 && m_priceList_ID <= 0) {
				priceListField.setSelectedIndex(1);
				m_priceList_ID = priceListKeyNamePair[i].getKey();
			}
		}
		priceListField.setEnabled(true);
		priceListField.addActionListener(this);
		// row1.appendCellChild(priceListField,2);

		// row1.appendCellChild(total,2);
		total.setStyle("font-weight:bold");
		// row1.appendCellChild(totField,2);

		row1 = rows.newRow();

		row1.appendCellChild(priorityLabel, 1);
		priorityLabel.setStyle("font-weight:bold;color: #FB2C36");
		priorityField.setRows(1);
		priorityField.setMold("select");
		priorityField.setName("type");
		KeyNamePair[] priorityKeyNamePair = getPriorityList();
		priorityField.setRows(1);
		priorityField.setMold("select");
		// priorityField.setWidth("98%");
		ZKUpdateUtil.setWidth(priorityField, "100%");
		for (int i = 0; i < priorityKeyNamePair.length; i++) {
			priorityField.appendItem(priorityKeyNamePair[i].getName(), priorityKeyNamePair[i]);
		}
		priorityField.setEnabled(true);
		priorityField.addActionListener(this);
		row1.appendCellChild(priorityField, 3);

		dateDocLabel.setStyle("font-weight:bold;color: #FB2C36"); // ;color:#666699
		row1.appendCellChild(dateDocLabel, 1);
		// current date
		dateDocField.setValue(Env.getContextAsDate(Env.getCtx(), "#Date"));
		row1.appendCellChild(dateDocField.getComponent(), 3);
		dateDocField.addValueChangeListener(this);

		dateRequiredLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(dateRequiredLabel, 1);
		row1.appendCellChild(dateRequiredField.getComponent(), 3);
		dateRequiredField.addValueChangeListener(this);

 
		row1 = rows.newRow();

		Desc.setValue("Description");
		Desc.setStyle("font-weight:bold;");
		Desc.setMultiline(true);
		row1.appendCellChild(Desc, 1);
		descriptn.setMultiline(true);
		row1.appendCellChild(descriptn, 9);
		descriptn.setStyle("width:98%;left:10%");

		// bFile.setLabel("Select File to Attachment");//Msg.getMsg(Env.getCtx(),
		// "FileImportFile"));
		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));
		bFile.setStyle("font-weight:bold;height: 30px;color: blue");
		bFile.setSclass("txt-btn");
		bFile.setTooltiptext(Msg.getMsg(Env.getCtx(), "FileImportFileInfo"));
		bFile.setUpload(AdempiereWebUI.getUploadSetting());
		bFile.addEventListener(Events.ON_UPLOAD, this);
		ZKUpdateUtil.setWidth(bFile, "100%");
		// ZKUpdateUtil.setHeight(bFile, "100%");
		row1.appendCellChild(bFile, 2);
		bFile.setImage(ThemeManager.getThemeResource("images/Attachment24.png"));

		row1.setStyle("border-width:0.1px;background-color :#E6E6FA");
		prodLabel.setValue("Product");
		prodLabel.setStyle("font-weight:bold");
		// row1.appendCellChild(prodLabel,1);
		// row1.appendCellChild(productSearch.getComponent(),4);

		// row1.appendCellChild(total,2);
		total.setStyle("font-weight:bold");
		// row1.appendCellChild(totField,2);

		grpProductPanel.appendChild(productListPanel);
		productListPanel.setVisible(true);

		Grid productLayout = new Grid();
		// productLayout.setHeight("100%");
		productListPanel.appendChild(productLayout);
		productLayout.setVisible(true);
		Rows prows = null;
		prows = productLayout.newRows();

		row1 = prows.newRow();

		row1.appendCellChild(activityLabel1, 1);
		activityLabel1.setStyle("font-weight:bold;color: #FB2C36");
		activityField1.setRows(1);
		activityField1.setMold("select");
		activityField1.setName("type");
		KeyNamePair[] aListKeyNamePair = getActivity();
		// activityField.setWidth("150px");
		ZKUpdateUtil.setWidth(activityField1, "100%");
		for (int i = 0; i < aListKeyNamePair.length; i++) {

			activityField1.appendItem(aListKeyNamePair[i].getName(), aListKeyNamePair[i]);
		}
		activityField1.setEnabled(true);
		activityField1.addActionListener(this);
		row1.appendCellChild(activityField1, 3);

//		row1.appendCellChild(functionLabel, 1);
//		functionLabel.setStyle("font-weight:bold;color: #FB2C36");
//		functionField.setRows(1);
//		functionField.setMold("select");
//		functionField.setName("type");
//		KeyNamePair[] functionKeyNamePair = getfunction();
//		functionField.setRows(1);
//		functionField.setMold("select");
//		functionField.setWidth("98%");
//		for (int i = 0; i < functionKeyNamePair.length; i++) {
//			functionField.appendItem(functionKeyNamePair[i].getName(), functionKeyNamePair[i]);
//		}
//		functionField.setEnabled(true);
//		functionField.addActionListener(this);
//		row1.appendCellChild(functionField, 2);

		Descline.setValue("Specification");
		Descline.setStyle("font-weight:bold;");
		Descline.setMultiline(true);
		row1.appendCellChild(Descline, 1);
		descriptnline.setMultiline(true);
		row1.appendCellChild(descriptnline, 10);
		descriptnline.setStyle("width:98%;left:10%");

		dateRequiredLabel1.setStyle("font-weight: bold");
		row1.appendCellChild(dateRequiredLabel1, 2);
		row1.appendCellChild(dateRequiredField1.getComponent(), 2);
		dateRequiredField1.addValueChangeListener(this);

		// row1.appendCellChild(checkClbl, 1);
		checkClbl.setStyle("font-weight:bold");
		isCharge.addActionListener(this);
		// row1.appendCellChild(isCharge, 1);

		row1 = prows.newRow();

//		row1.appendCellChild(parentCategoryTypeLabel, 1);
//		parentCategoryTypeLabel.setStyle("font-weight:bold;color: #FB2C36");
//		row1.appendCellChild(parentCategoryTypeField.getComponent(), 2);
//		ZKUpdateUtil.setWidth(parentCategoryTypeField.getComponent(), "100%");
		//
		row1.appendCellChild(subCategoryTypeLabel, 1);
		subCategoryTypeLabel.setStyle("font-weight:bold");
		row1.appendCellChild(subCategoryTypeField.getComponent(), 3);
		ZKUpdateUtil.setWidth(subCategoryTypeField.getComponent(), "100%");
		//
		prodLabel.setStyle("font-weight:bold;color: #FB2C36");
		row1.appendCellChild(prodLabel, 1);
		row1.appendCellChild(productSearch.getComponent(), 4);
		ZKUpdateUtil.setWidth(productSearch.getComponent(), "100%");
		// productSearch.setVisible(false);
		// productSearch.setVisible(false);

		row1.appendCellChild(uomLabel, 1);
		row1.appendCellChild(uomField, 1);
		uomLabel.setStyle("font-weight:bold");

		// row1 = prows.newRow();
		row1.appendCellChild(avlQtyLabel, 1);
		avlQtyLabel.setStyle("font-weight:bold");
		row1.appendCellChild(avlQtyField, 2);

		row1.appendCellChild(qtyLabel, 1);
		qtyLabel.setStyle("font-weight:bold;color: #FB2C36");
		qtyField.setValue(null);
		qtyField.setReadWrite(true);
		row1.appendCellChild(qtyField.getComponent(), 2);
		qtyField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(qtyField.getComponent(), "100%");

		row1.appendCellChild(stpriceLabel, 1);
		stpriceLabel.setStyle("font-weight:bold");
		row1.appendCellChild(stpriceField.getComponent(), 2);
		stpriceField.setValue("" + BigDecimal.ONE);
		stpriceField.setReadWrite(true);
		stpriceField.addValueChangeListener(this);
		ZKUpdateUtil.setWidth(stpriceField.getComponent(), "100%");

		// addProductbtn.setImage(ThemeManager.getThemeResource("images/Add.png"));
		addProductbtn.setVisible(true);
		addProductbtn.setEnabled(true);
		addProductbtn.addActionListener(this);
		addProductbtn.setWidth("180px");
		addProductbtn.setStyle("color: blue ;font-weight:bold");
		row1.appendCellChild(addProductbtn, 2);
		addProductbtn.setIconSclass("z-icon-New");

		grpSelectionPanel.appendChild(caption);
		grpSelectionPanel.appendChild(selectionPanel);

		confirmPanel.setEnabled("Ok", true);
		confirmPanel.addActionListener(this);
	}

	/**
	 * Get Array of getWareHouses
	 * 
	 * @return wareHouses
	 */
	private KeyNamePair[] getWareHouses(String orgId) {
		boolean isaccess = false;
		String sql1 = "select m_warehouse_id from T_ADwarehouse where  isactive ='Y'  and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and M_Warehouse_ID in( select M_Warehouse_ID  from  T_ADWarehouse where "
					+ " isactive ='Y' and AD_User_ID = " + AD_User_ID + " and ad_org_ID = " + AD_Org_ID + ") ";
		}

		String sql = ""
				+ "SELECT M_Warehouse_ID,Name  FROM  M_Warehouse WHERE  isActive='Y'  and isintransit ='N' and AD_Org_ID="
				+ orgId + extq + " ORDER BY Name";// 17 June 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "M_Warehouse", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getWareHouses

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getDocType() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT C_Doctype_ID,name  FROM  C_Doctype  " + " WHERE  isActive='Y' "
				+ " and docbasetype='POR' "
				// + " and name in('Purchase Requisition', 'Store Requisition') "
				// + " and name not in('Bill Checking') "
				+ " and (lower(name) like '%requisition%') " + " and AD_Client_ID=" + AD_Client_ID + " ORDER BY name"; // 17
																														// June
																														// 09

		return DB.getKeyNamePairs(
				MRole.getDefault().addAccessSQL(sql, "C_Doctype", MRole.SQL_NOTQUALIFIED, MRole.SQL_RO), true);
	} // getDocType

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getPriceList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "" + "SELECT M_PriceList_ID,name  FROM  M_PriceList  "
				+ " WHERE  isActive='Y' and isSoPriceList='N' and AD_Client_ID=" + AD_Client_ID + " and (ad_org_ID = "
				+ AD_Org_ID + " or ad_org_ID=0)" + " ORDER BY ad_org_ID desc"
		// + "name"
		; // 17 June 09

		return DB.getKeyNamePairs(sql, true);
	} // getDocType

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getPriorityList() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

		String sql = "SELECT AD_Ref_List_ID,name FROM AD_Ref_List WHERE AD_Reference_ID=154 and isActive='Y'";

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	/**
	 * Get Array of getDocType
	 * 
	 * @return DocType
	 */
	private KeyNamePair[] getfunction() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User1_ID from T_Function where " + "isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_ElementValue_ID in( select User1_ID  " + "      from  T_Function where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U1' AND ase.AD_Client_ID=" + AD_Client_ID + ")" + extq + " ";

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	private KeyNamePair[] getLocation() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		boolean isaccess = false;
		String sql1 = "select User2_ID from T_Location where " + "isactive ='Y' and ad_user_id=" + AD_User_ID
				+ " and ad_org_ID = " + AD_Org_ID;
		PreparedStatement pstmt1 = null;
		ResultSet rs1 = null;
		try {
			pstmt1 = DB.prepareStatement(sql1, null);
			// pstmt1.setInt(1, org.getKey());
			rs1 = pstmt1.executeQuery();

			if (rs1.next()) {
				isaccess = true;

			}
			rs1.close();
			pstmt1.close();

		} catch (SQLException ex) {
			log.log(Level.SEVERE, "getWarehouses", ex);
		} finally {
			DB.close(rs1, pstmt1);
			rs1 = null;
			pstmt1 = null;
		}

		String extq = "";
		if (isaccess) {

			extq = " and C_ElementValue_ID in( select User2_ID  " + "      from  T_Location where  isactive ='Y' "
					+ "and AD_User_ID =    " + AD_User_ID + "" + " and ad_org_ID = " + AD_Org_ID + " ) ";
		}

		String sql = "Select C_ElementValue_ID,name from C_ElementValue \n" + // value||'-'||
				"where C_ElementValue.IsActive='Y' AND C_ElementValue.IsSummary='N' \n"
				+ "AND C_ElementValue.C_Element_ID IN (SELECT C_Element_ID FROM C_AcctSchema_Element ase "
				+ " WHERE ase.ElementType='U2' AND ase.AD_Client_ID=" + AD_Client_ID + ") " + extq;

		return DB.getKeyNamePairs(sql, true);

	} // getDocType

	private KeyNamePair[] getUOM(int M_Product_ID) {
		String sql = " Select C_UOM_ID,UOMSymbol from C_UOM where" + " ( " + " EXISTS ( "
		/* UOM is a default UOM and no product selected */
				+ " SELECT * FROM C_UOM uu WHERE C_UOM.C_UOM_ID=uu.C_UOM_ID AND IsActive ='Y' AND IsDefault='Y' AND "
				+ M_Product_ID + "=0) " + " OR EXISTS ( "
				/* UOM is the products UOM */
				+ " SELECT * FROM M_Product p WHERE C_UOM.C_UOM_ID=p.C_UOM_ID AND p.M_Product_ID=" + M_Product_ID + ") "
				+ " OR EXISTS ( "
				/*
				 * For the products UOM there is a conversion that is explicitly bound to the
				 * product
				 */
				+ " SELECT * FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND p.M_PRODUCT_ID=c.M_Product_ID AND c.IsActive ='Y' ) "
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID=" + M_Product_ID + " ) " + " OR EXISTS ( "
				/*
				 * For the products UOM there is a conversion that is not bound to any product
				 * explicitly
				 */
				+ " SELECT * "
				+ " FROM M_Product p INNER JOIN C_UOM_Conversion c ON (p.C_UOM_ID=c.C_UOM_ID AND c.M_Product_ID IS NULL AND c.IsActive ='Y' )"
				+ " WHERE C_UOM.C_UOM_ID=c.C_UOM_TO_ID AND p.M_Product_ID=" + M_Product_ID + ")"
				+ ") order by UOMSymbol ";
		return DB.getKeyNamePairs(sql, true);

	} // getDiscountCategory

	public void valueChange(ValueChangeEvent e) {
		// TODO Auto-generated method stub
		String name = e.getPropertyName();
		Object value = e.getNewValue();
		Object source = e.getSource();

//		if (source == parentCategoryTypeField) {
//			parent_M_Product_Category_ID = 0;
//			if (value != null) {
//				parent_M_Product_Category_ID = Integer.parseInt(("" + value));
//			}
//
//			//
//			Env.setContext(Env.getCtx(), m_WindowNo, "parent_M_Product_Category_ID", parent_M_Product_Category_ID);
//			sub_M_Product_Category_ID = 0;
//			subCategoryTypeField.actionRefresh();
//			//
//			Env.setContext(Env.getCtx(), m_WindowNo, "M_Product_Category_Slct", parent_M_Product_Category_ID);
//			M_Product_ID = 0;
//			productSearch.actionRefresh();
//			//
//		}
		//
		if (source == subCategoryTypeField) {
			sub_M_Product_Category_ID = 0;
			if (value != null) {
				sub_M_Product_Category_ID = Integer.parseInt(("" + value));
			}

			// 2025-10-13 added by shanzida
			Env.setContext(Env.getCtx(), m_WindowNo, "sub_M_Product_Category_ID", sub_M_Product_Category_ID);
			parent_M_Product_Category_ID = 0;
			parentCategoryTypeField.actionRefresh();
			// end 2025-10-13
			//
			Env.setContext(Env.getCtx(), m_WindowNo, "M_Product_Category_Slct", sub_M_Product_Category_ID);
			M_Product_ID = 0;
			productSearch.setValue(null); // 2025-10-07
			productSearch.actionRefresh();

		}
		//

		if (((String) name).equals("AD_Org_ID")) {
			if (value != "") {
				AD_Org_ID = Integer.parseInt(("" + value));
			}
			// 2025-10-07 added by shanzida
			KeyNamePair[] keyNamePair = getWareHouses("" + AD_Org_ID);
			wareHouseField.removeAllItems();
			for (int i = 0; i < keyNamePair.length; i++) {
				wareHouseField.appendItem(keyNamePair[i].getName(), keyNamePair[i]);
			}
			// 2025-10-07
		} else if (((String) name).equals("C_Charge_ID")) {
			C_Charge_ID = 0;
			if (value != "") {
				C_Charge_ID = Integer.parseInt(("" + value));
			}

		} else if (name.equals("M_Product_ID")) {
			if (value != null) {
				M_Product_ID = ((Integer) value).intValue();
				MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
				uomField.setValue("");
				if (mp.getC_UOM_ID() > 0) {
					MUOM mpu = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);
					C_UOM_ID = mp.getC_UOM_ID();
					uomField.setValue(mpu.getUOMSymbol());

				}

				avlQtyField.setValue("" + getAvlQty(M_Product_ID, m_Warehouse_ID).setScale(2, BigDecimal.ROUND_FLOOR));

				BigDecimal rate = Env.ZERO;

				rate = getRatefromPO(M_Product_ID, AD_Org_ID);
				System.out.println("Rate11111111:" + rate);
				if (rate == null) {
					rate = Env.ONE;
					// rate = getRate(M_Product_ID,AD_Org_ID);
				}

				// BigDecimal rate = getRate(M_Product_ID,AD_Org_ID);
				String amt = df.format(rate.setScale(2, BigDecimal.ROUND_HALF_UP));
				priceField.setValue(amt);

				if (rate != null && rate.compareTo(Env.ZERO) == 1) {
					stpriceField.setValue(rate);
				} else {
					stpriceField.setValue(null);
				}
			}
		} else if (name.equals("qtyField")) {
			qtyField.setValue(value);
			if (value != null) {
				BigDecimal qty = (BigDecimal) value;

				if (qty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO.");
					qtyField.setValue(null);
					return;
				}
			}
		}

		else if (name.equals("priceField")) {
			stprice = (BigDecimal) stpriceField.getValue(); // 11-11-2020
		}

		if (name.equals("productEtrAmt")) {
			// bpartnerSearch.setValue(value);////
			if (m_rateList.contains(source)) {

				for (int j = 0; j < m_rateList.size(); j++) {
					WNumberEditor productEnteredAmt = (WNumberEditor) m_rateList.get(j);
					if (productEnteredAmt.equals(source)) {
						productEnteredAmt.setValue(value);

						BigDecimal total = Env.ZERO;
						if (m_selectionList != null && m_selectionList.size() > 0) {
							for (int i = 0; i < m_selectionList.size(); i++) {
								// int prod_id=(Integer)m_reqProdList.get(i);
								// int uom_ID=(Integer)m_reqUOMList.get(i);
								WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
								WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
								BigDecimal rate = new BigDecimal(ratefield.getValue() + "");
								// end

								BigDecimal qty = (BigDecimal) rqtyField.getValue();
								WNumberEditor tratefield = (WNumberEditor) m_ratetotalList.get(i);
								tratefield.setValue(rate.multiply(qty));
								total = total.add(rate.multiply(qty));
							}
						}

						totField.setValue(total.toString());
						addTotal();
					}
				}

			}
		}
		if (name.equals("rqtyField")) {
			// bpartnerSearch.setValue(value);////
			if (m_reqQtyList.contains(source)) {

				for (int j = 0; j < m_reqQtyList.size(); j++) {
					WNumberEditor qtyfield = (WNumberEditor) m_reqQtyList.get(j);
					if (qtyfield.equals(source)) {
						qtyfield.setValue(value);

						BigDecimal total = Env.ZERO;
						if (m_selectionList != null && m_selectionList.size() > 0) {
							for (int i = 0; i < m_selectionList.size(); i++) {
								// int prod_id=(Integer)m_reqProdList.get(i);
								// int uom_ID=(Integer)m_reqUOMList.get(i);
								WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
								WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
								BigDecimal rate = new BigDecimal(ratefield.getValue() + "");
								// end

								BigDecimal qty = (BigDecimal) rqtyField.getValue();
								WNumberEditor tratefield = (WNumberEditor) m_ratetotalList.get(i);
								tratefield.setValue(rate.multiply(qty));
								total = total.add(rate.multiply(qty));
							}
						}

						totField.setValue(total.toString());
						addTotal();
					}
				}
			}
		}
		if (name.equals("m_rateList")) {
			// bpartnerSearch.setValue(value);////
			if (m_rateList.contains(source)) {

				for (int j = 0; j < m_reqQtyList.size(); j++) {
					WNumberEditor qtyfield = (WNumberEditor) m_reqQtyList.get(j);
					if (qtyfield.equals(source)) {
						qtyfield.setValue(value);

						BigDecimal total = Env.ZERO;
						if (m_selectionList != null && m_selectionList.size() > 0) {
							for (int i = 0; i < m_selectionList.size(); i++) {
								// int prod_id=(Integer)m_reqProdList.get(i);
								// int uom_ID=(Integer)m_reqUOMList.get(i);
								WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
								WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
								BigDecimal rate = new BigDecimal(ratefield.getValue() + "");
								// end

								BigDecimal qty = (BigDecimal) rqtyField.getValue();
								WNumberEditor tratefield = (WNumberEditor) m_ratetotalList.get(i);
								tratefield.setValue(rate.multiply(qty));
								total = total.add(rate.multiply(qty));
							}
						}

						totField.setValue(total.toString());
						addTotal();
					}
				}

			}
		} else if (source == dateRequiredField) {

			if (value != null) {

			}
			// Date Required Will be ≥ Document Date
			Timestamp dateRequired = (Timestamp) dateRequiredField.getValue();
			Timestamp dateDoc = (Timestamp) dateDocField.getValue();

			dateRequired = Util.removeTime(dateRequired);
			dateDoc = Util.removeTime(dateDoc);

			if (dateRequired.before(dateDoc)) {
				dateRequiredField.setValue(null);
				FDialog.error(m_WindowNo, form, "Error",
						"Date Required should be greater than or equal to Document Date");
				return;
			}

			//
			Timestamp now = new Timestamp(System.currentTimeMillis());
			now = Util.removeTime(now);

			if (dateRequired.before(now)) {
				dateRequiredField.setValue(null);
				FDialog.error(m_WindowNo, form, "Error", "Date Required should be greater than or equal to today");
				return;
			}
			//

			// end
		} else if (source == dateRequiredField1) {
			if (dateRequiredField1.getValue() != null) {
				Timestamp dateRequired = (Timestamp) dateRequiredField1.getValue();
				Timestamp dateRequiredHead = (Timestamp) dateRequiredField.getValue();

				if (dateRequiredHead == null) {
					dateRequiredField1.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Please select Date Required(Header) ");
					return;
				}

				dateRequired = Util.removeTime(dateRequired);
				dateRequiredHead = Util.removeTime(dateRequiredHead);

				if (dateRequired.after(dateRequiredHead)) {
					dateRequiredField1.setValue(null);
					FDialog.error(m_WindowNo, form, "Error",
							"Date Required(Line) should not be greater than Date Required (Header)");
					return;
				}

				//
				Timestamp now = new Timestamp(System.currentTimeMillis());
				now = Util.removeTime(now);

				if (dateRequired.before(now)) {
					dateRequiredField.setValue(null);
					FDialog.error(m_WindowNo, form, "Error", "Date Required should be greater than or equal to today");
					return;
				}
				//
			}
		}
		//
		else if (source == dateDocField) {

			if (value != null) {
				Timestamp dateDoc = (Timestamp) dateDocField.getValue();
				Timestamp now = new Timestamp(System.currentTimeMillis());
				now = Util.removeTime(now);

				if (dateDoc.before(now)) {
					dateDocField.setValue(now);
					FDialog.error(m_WindowNo, form, "Error", "Document Date should be greater than or equal to today");
					return;
				}
			}
		}
	}

	private BigDecimal getRate(int M_Product_ID, int AD_Org_ID) {

		BigDecimal rate = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		/*
		 * String sql = "select pricestd from M_ProductPrice " +
		 * " Where AD_Client_ID = " +AD_Client_ID+ //" AND  AD_Org_ID = "+AD_Org_ID +
		 * " AND M_Product_ID = "+M_Product_ID
		 * +" AND M_ProductPrice_ID = "+m_priceList_ID ;
		 */

		String sql = " select pr.pricestd\n" + "from 	M_ProductPrice  pr\n"
				+ "	Join M_PriceList_Version prv on (prv.M_PriceList_Version_ID = pr.M_PriceList_Version_ID)\n"
				+ "Where 	pr.AD_Client_ID = " + AD_Client_ID + "\n" + "	AND pr.M_Product_ID = " + M_Product_ID
				+ " \n" + "	AND prv.M_PriceList_ID = " + m_priceList_ID;

		log.fine("rateSql=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return rate;
	}

	public void onEvent(Event e) throws Exception {
		log.config(e.getName());
		Object source = e.getTarget();
		if (source == wareHouseField) {
			m_Warehouse_ID = 0;
			ListItem listitemWareHouse = wareHouseField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				m_Warehouse_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
		}
		// ====================
		else if (source == productSearch.getComponent()) {
			// System.out.println("test: ");

			if (e.getName().equals(Events.ON_CLICK)) {
				// System.out.println("ON_CLICK: ");
			}
			if (e.getName().equals(Events.ON_CHANGING)) {

				InputEvent inputEvent = (InputEvent) e;
				String v = ((InputEvent) e).getValue();
				// //System.out.println("change value: "+v);
				v = v.toLowerCase();

				int AD_Column_ID = gq.getColumnID("M_Product", "M_Product_ID");
				int ref_ID = gq.getReference("M_Product"); // 173
				String ValidationCode = " M_Product.isActive = 'Y' ";

				if (inputEvent.getStart() > 0) {
					{
						if (!Util.isEmpty(v)) {

							if (productSearch.getComponent().getItemCount() > 0)
								productSearch.getComponent().removeAllItems();

							productSearch.getComponent().appendItem(" ", -1);

							ValidationCode = " M_Product.isActive = 'Y' " + "and M_Product.M_Product_ID in "
									+ " (select M_product_ID from M_product where lower(name) like '%" + v + "%' )"
									+ "";
							MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID,
									DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Product_ID", ref_ID, false,
									ValidationCode);

							Lookup lookup = partnerL;
							lookup.refresh();

							int size = lookup.getSize();
							for (int i = 0; i < size; i++) {
								Object obj = lookup.getElementAt(i);
								if (obj instanceof KeyNamePair) {

									KeyNamePair lookupKNPair = (KeyNamePair) obj;
									boolean match = false;

									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										productSearch.getComponent().appendItem(
												lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
												lookupKNPair.getKey());

									}
								} else if (obj instanceof ValueNamePair) {
									ValueNamePair lookupKNPair = (ValueNamePair) obj;
									boolean match = false;

									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										productSearch.getComponent().appendItem(
												lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
												lookupKNPair.getValue());
									}
								} else if (obj instanceof MLocator) {
									MLocator lookupKNPair = (MLocator) obj;
									boolean match = false;

									match = obj.toString().toLowerCase().contains(v);
									if (match) {
										productSearch.getComponent().appendItem(
												lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
												lookupKNPair.getM_Locator_ID());
									}
								}
							}

						} else {
							if (productSearch.getComponent().getItemCount() > 0)
								productSearch.getComponent().removeAllItems();

							productSearch.getComponent().appendItem(" ", -1);

							ValidationCode = " M_Product.isActive = 'Y' "

									+ "";
							MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID,
									DisplayType.Table, Env.getLanguage(Env.getCtx()), "M_Product_ID", ref_ID, false,
									ValidationCode);

							Lookup lookup = partnerL;
							lookup.refresh();

							int size = lookup.getSize();
							for (int i = 0; i < size; i++) {
								Object obj = lookup.getElementAt(i);
								if (obj instanceof KeyNamePair) {

									KeyNamePair lookupKNPair = (KeyNamePair) obj;
									boolean match = false;
									productSearch.getComponent().appendItem(
											lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
											lookupKNPair.getKey());

								} else if (obj instanceof ValueNamePair) {
									ValueNamePair lookupKNPair = (ValueNamePair) obj;
									boolean match = false;
									productSearch.getComponent().appendItem(
											lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
											lookupKNPair.getValue());

								} else if (obj instanceof MLocator) {
									MLocator lookupKNPair = (MLocator) obj;
									boolean match = false;
									productSearch.getComponent().appendItem(
											lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
											lookupKNPair.getM_Locator_ID());
								}
							}
						}
					}
				}

				if (Util.isEmpty(v)) {

					if (productSearch.getComponent().getItemCount() > 0)
						productSearch.getComponent().removeAllItems();

					productSearch.getComponent().appendItem(" ", -1);

					ValidationCode = " M_Product.isActive = 'Y' ";

					MLookup partnerL = MLookupFactory.get(Env.getCtx(), m_WindowNo, AD_Column_ID, DisplayType.Table,
							Env.getLanguage(Env.getCtx()), "M_Product_ID", ref_ID, false, ValidationCode);

					Lookup lookup = partnerL;
					lookup.refresh();

					int size = lookup.getSize();
					for (int i = 0; i < size; i++) {
						Object obj = lookup.getElementAt(i);
						if (obj instanceof KeyNamePair) {

							KeyNamePair lookupKNPair = (KeyNamePair) obj;
							boolean match = false;
							productSearch.getComponent().appendItem(
									lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
									lookupKNPair.getKey());

						} else if (obj instanceof ValueNamePair) {
							ValueNamePair lookupKNPair = (ValueNamePair) obj;
							boolean match = false;
							productSearch.getComponent().appendItem(
									lookupKNPair.getName().length() == 0 ? " " : lookupKNPair.getName(),
									lookupKNPair.getValue());

						} else if (obj instanceof MLocator) {
							MLocator lookupKNPair = (MLocator) obj;
							boolean match = false;
							productSearch.getComponent().appendItem(
									lookupKNPair.getValue().length() == 0 ? " " : lookupKNPair.getValue(),
									lookupKNPair.getM_Locator_ID());
						}
					}

				}

				if (productSearch.getComponent().getItemCount() > 0) {
				}
			}
		}
		// ======================
//		else if (source == functionField) {
//			function_ID = 0;
//			ListItem listitemWareHouse = functionField.getSelectedItem();
//			KeyNamePair wareHouseFieldKeyNamePair = null;
//			Object wareHouseFieldvalue = null;
//
//			if (listitemWareHouse != null) {
//				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
//				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
//				function_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
//			}
//		}
		else if (e instanceof UploadEvent) {
			UploadEvent ue = (UploadEvent) e;
			processUploadMedia(ue.getMedia());

		}
//		else if (source == locationField) {
//			location_ID = 0;
//			ListItem listitemWareHouse = locationField.getSelectedItem();
//			KeyNamePair wareHouseFieldKeyNamePair = null;
//			Object wareHouseFieldvalue = null;
//
//			if (listitemWareHouse != null) {
//				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
//				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
//				location_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
//			}
//		} 
		else if (source == priceListField) {
			m_priceList_ID = 0;
			ListItem listitemWareHouse = priceListField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				m_priceList_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
		} else if (source == priorityField) {
			priority_ID = 0;
			ListItem listitemWareHouse = priorityField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				priority_ID = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
		} else if (source == docTypeField) {
			c_doctype_id = 0;
			ListItem listitemWareHouse = docTypeField.getSelectedItem();
			KeyNamePair wareHouseFieldKeyNamePair = null;
			Object wareHouseFieldvalue = null;

			if (listitemWareHouse != null) {
				wareHouseFieldKeyNamePair = (KeyNamePair) listitemWareHouse.getValue();
				wareHouseFieldvalue = wareHouseFieldKeyNamePair.getKey();
				c_doctype_id = Integer.valueOf(wareHouseFieldvalue + "").intValue();
			}
			// qtyField.getComponent().getDecimalBox().setFocus(true);
			// qtyField.getComponent().getDecimalbox().setFocus(true);

		} else if (source == uomField) {
			C_UOM_ID = 0;
			/*
			 * ListItem listitemWareHouse = uomField.getSelectedItem(); KeyNamePair
			 * wareHouseFieldKeyNamePair = null; Object wareHouseFieldvalue=null;
			 * 
			 * if (listitemWareHouse != null) { wareHouseFieldKeyNamePair =
			 * (KeyNamePair)listitemWareHouse.getValue(); wareHouseFieldvalue=
			 * wareHouseFieldKeyNamePair.getKey(); C_UOM_ID=Integer.valueOf(
			 * wareHouseFieldvalue+"").intValue(); }
			 */
			if (C_UOM_ID > 0)
				qtyField.getComponent().getDecimalbox().setFocus(true);

		} else if (source == activityField1) {
			Segment_ID = 0;
			ListItem listPeriod = activityField1.getSelectedItem();
			Object levelFieldValue = null;
			KeyNamePair levelFieldKeyNamePair = null;
			if (listPeriod != null) {
				levelFieldKeyNamePair = (KeyNamePair) listPeriod.getValue();
				levelFieldValue = levelFieldKeyNamePair.getKey();
				Segment_ID = Integer.valueOf(levelFieldValue + "").intValue();
			}
		}

		else if (source == copyReqField) {
			String copyReqNo = copyReqField.getValue();
			int req_ID = 0;

			StringBuffer sql = new StringBuffer("");
			int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
			String sqlExt1 = "";

			sql = new StringBuffer("");
			sql.append("select M_Requisition_ID from M_Requisition " + " Where AD_Client_ID= " + AD_Client_ID
					+ " AND  lower(documentno) ='" + copyReqNo.toLowerCase() + "'");

			log.fine("InvSQL=" + sql.toString());
			Boolean conf = false;
			try {
				PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				if (rs.next()) {
					req_ID = rs.getInt(1);
				}
				rs.close();
				pstmt.close();
			} catch (SQLException ex) {
				log.log(Level.SEVERE, sql.toString(), ex);
			}

			if (req_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Please enter a valid requisition. Requisition No : " + copyReqNo);
				copyReqField.setValue(null);
				return;
			}

			MRequisitionExt rq = new MRequisitionExt(Env.getCtx(), req_ID, null);

			/*
			 * if(!rq.getDocStatus().equals("CO") || !rq.getDocStatus().equals("CO")) {
			 * FDialog.error(m_WindowNo, form, "Error",
			 * "Entered requisition is not completed or closed.");
			 * copyReqField.setValue(null); return; }
			 */

			int reqLine_ID = 0;

			StringBuffer sql1 = new StringBuffer("");
			sql1.append("select M_RequisitionLine_ID from M_RequisitionLine "
					+ " Where isActive='Y' and M_Requisition_ID= " + req_ID);

			log.fine("InvSQL=" + sql1.toString());

			try {
				PreparedStatement pstmt = DB.prepareStatement(sql1.toString(), null);
				ResultSet rs = pstmt.executeQuery();
				while (rs.next()) {
					reqLine_ID = rs.getInt(1);
					MRequisitionLineExt rql = new MRequisitionLineExt(Env.getCtx(), reqLine_ID, null);
					int M_Product_ID = rql.getM_Product_ID();
					int C_UOM_ID = rql.getC_UOM_ID();
					BigDecimal qty = rql.getQty();
					// =========copy rate from reqLine
					BigDecimal rate = rql.getPriceActual();
					// end
					if (m_reqProdList.contains(M_Product_ID)) {
						// FDialog.error(m_WindowNo, form, "Error", "Entered Product Already Exist.");
						continue;
					}
					if (m_selectionList != null && m_selectionList.size() > 0) {
						int sl = m_selectionList.size() + 1;
						addDisplay(sl, qty, M_Product_ID, C_UOM_ID, rate, 0, 0, 0);
					} else {
						addReqList();
						addDisplay(1, qty, M_Product_ID, C_UOM_ID, rate, 0, 0, 0);
					}

				}
				rs.close();
				pstmt.close();
			} catch (SQLException ex) {
				log.log(Level.SEVERE, sql.toString(), ex);
			}

		} else if (source == addProductbtn) {

			if (m_priceList_ID <= 0) {
				FDialog.error(m_WindowNo, form, "Error", "PriceList not found");
				return;
			}

			if (m_reqProdList.contains(M_Product_ID)) {
				FDialog.error(m_WindowNo, form, "Error", "Product already exists");
				return;
			}
			addProductinPanel();
		}

		else if (source instanceof Checkbox || source instanceof Radio) {
			cmd_selection(source);
			// enableOK();
		} else if (confirmPanel.getButton("Ok").equals(e.getTarget())) {
			isCheck();
		} else if (confirmPanel.getButton("Cancel").equals(e.getTarget())) {
			SessionManager.getAppDesktop().closeActiveWindow();
		}
	}

	private void addProductinPanel() {

		if (Segment_ID <= 0) {
			stpriceField.setValue(null);
			FDialog.error(m_WindowNo, form, "Error", "Please select Cost Center");
			return;

		}
//		if (function_ID <= 0) {
//			stpriceField.setValue(null);
//			FDialog.error(m_WindowNo, form, "Error", "Please select Department");
//			return;
//
//		}

		if (selected_M_Product_Category_ID > 0) {

			if (sub_M_Product_Category_ID > 0) {
				if (selected_M_Product_Category_ID != sub_M_Product_Category_ID) {
					// FDialog.error(m_WindowNo, form, "Error", "Category mismatched with selected
					// product");
					// return;
				}

			} else if (parent_M_Product_Category_ID > 0) {
				if (selected_M_Product_Category_ID != parent_M_Product_Category_ID) {
					// FDialog.error(m_WindowNo, form, "Error", "Category mismatched with selected
					// product");
					// return;
				}
			}

		}

		if (dateRequiredField1.getValue() != null) {
			Timestamp dateRequired = (Timestamp) dateRequiredField1.getValue();
			Timestamp dateRequiredHead = (Timestamp) dateRequiredField.getValue();

			if (dateRequiredHead == null) {
				stpriceField.setValue(null);
				FDialog.error(m_WindowNo, form, "Error", "Please select Date Required(Header) ");
				return;
			}

			dateRequired = Util.removeTime(dateRequired);
			dateRequiredHead = Util.removeTime(dateRequiredHead);

			if (dateRequired.after(dateRequiredHead)) {
				stpriceField.setValue(null);
				FDialog.error(m_WindowNo, form, "Error",
						"Date Required(Line) should not be greater than Date Required (Header)");
				return;
			}
		}

		if (M_Product_ID <= 0) {
			stpriceField.setValue(null);
			confirmPanel.setFocus(true);
			FDialog.error(m_WindowNo, form, "Error", "No Product Found.");
			return;
		}

		if (qtyField.getValue() == null) {
			FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO.");
			return;
		}

		BigDecimal qty = (BigDecimal) qtyField.getValue();

		if (qty.compareTo(Env.ZERO) <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO.");
			return;
		}

		stprice = (BigDecimal) stpriceField.getValue(); // 11-11-2020
		if (stprice == null || stprice.compareTo(Env.ZERO) <= 0) {
			// FDialog.error(m_WindowNo, form, "Error", "Price must be greater than ZERO.");
			// return;
		}
		//
		if (m_selectionList != null && m_selectionList.size() > 0) {
			int sl = m_selectionList.size() + 1;
			// addDisplay(sl,qty,M_Product_ID,C_UOM_ID);
			addDisplay(sl, qty, M_Product_ID, C_UOM_ID, stprice, C_Charge_ID, Segment_ID, function_ID);
		} else {
			addReqList();
			// addDisplay(1,qty,M_Product_ID,C_UOM_ID);
			addDisplay(1, qty, M_Product_ID, C_UOM_ID, stprice, C_Charge_ID, Segment_ID, function_ID);
		}

		C_Charge_ID = 0;
		chargeField.setValue(null);

		qtyField.setValue(Env.ONE);
		stpriceField.setValue(null);

		M_Product_ID = 0;
		productSearch.setValue(null);

		uomField.setValue("");
		qtyField.setValue(null);
		stpriceField.setValue(null);
		avlQtyField.setValue("");

		descriptnline.setValue("");

		addTotal();

	}

	public void addReqList() {

		if (m_selectionList.size() != 0) {
			m_selectionList.clear();
		}

		if (m_reqUOMList.size() != 0) {
			m_reqUOMList.clear();
		}
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		/*
		 * grpSelectProd.getChildren().clear(); EmpListPanel.getChildren().clear();
		 * productLayout.getChildren().clear();
		 */

		m_reqProdList.clear();
		m_reqUOMList.clear();
		m_reqQtyList.clear();
		m_reqChargeList.clear();
		m_rateList.clear();// --Added by ayesha
		m_ratetotalList.clear();
		m_descriptionList.clear();
		m_segmentList.clear();
		functionList.clear();
		daterequiredList.clear();
		totalAmountList.clear();

		LeaveColRow = productRows.newRow();
		// LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");
		LeaveColRow.setStyle("background-color: #6d98bc ;color:white; font-weight:bold;border-bottom:none");

		Label t = new Label("Delete");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("SL No");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Product");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Product Code");
		t.setStyle("font-weight: bold;color:white");
		// LeaveColRow.appendCellChild(t,2);

		t = new Label("Category");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("UOM");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Charge");
		t.setStyle("font-weight: bold;color:white");
		// LeaveColRow.appendCellChild(t,1);

		t = new Label("Available Qty");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Specification");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Cost Center");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Department");
		t.setStyle("font-weight: bold;color:white");
		// LeaveColRow.appendCellChild(t, 1);

		t = new Label("Date Required");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Qty");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Rate");
		t.setStyle("font-weight: bold;color:white");
		// LeaveColRow.appendCellChild(t, 1);

		t = new Label("Amount");
		t.setStyle("font-weight: bold;color:white");
		LeaveColRow.appendCellChild(t, 1);

		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setVisible(true);
		productLayout.setVisible(true);
		form.appendChild(grpSelectProd);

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
		TotalRow.appendCellChild(TotalLabel.rightAlign(), 20);
		TotalRow.appendCellChild(TotalQtyField.rightAlign(), 2);
		// TotalRow.appendCellChild(TotalrateField.rightAlign(), 2);
		TotalRow.appendCellChild(TotalAmtField.rightAlign(), 2);
		TotalQtyField.setStyle("font-weight: bold");
		TotalrateField.setStyle("font-weight:bold;");
		TotalAmtField.setStyle("font-weight:bold;");

	}

	private void addDisplay(int sl, BigDecimal qty, int M_Product_ID, int C_UOM_ID, BigDecimal rate, int c_Charge_ID,
			int segment_ID, int function_ID) {
		productRow = productRows.newRow();

		if (sl % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		Checkbox db = new Checkbox();
		db.setSelected(false);
		db.setEnabled(true);
		db.addActionListener(this);
		m_selectionList.add(db);
		productRow.appendCellChild(db, 1);

		Label t1 = new Label("" + sl);
		productRow.appendCellChild(t1, 1);

		if (M_Product_ID > 0) {
			MProduct prod = new MProduct(Env.getCtx(), M_Product_ID, null);
			Label pName = new Label("" + prod.getName());
			productRow.appendCellChild(pName, 2);

			productRow.appendCellChild(new Label(prod.getM_Product_Category().getName()), 1);

			MUOM um = new MUOM(Env.getCtx(), C_UOM_ID, null);
			productRow.appendCellChild(new Label("" + um.getUOMSymbol()), 1);
			selected_M_Product_Category_ID = prod.getM_Product_Category_ID();

		} else {
			Label pName = new Label("");
			productRow.appendCellChild(pName, 2);

			productRow.appendCellChild(new Label(""), 1);

			pName = new Label("");
			productRow.appendCellChild(pName, 1);
		}

		if (c_Charge_ID > 0) {
			MCharge ch = new MCharge(Env.getCtx(), c_Charge_ID, null);
			Label cName = new Label("" + ch.getName());
			// productRow.appendCellChild(cName, 1);
		} else {
			Label cName = new Label("");
			// productRow.appendCellChild(cName, 1);
		}
		m_reqChargeList.add(c_Charge_ID);

		if (M_Product_ID > 0)
			productRow.appendCellChild(
					new Label("" + getAvlQty(M_Product_ID, m_Warehouse_ID).setScale(2, BigDecimal.ROUND_FLOOR))
							.rightAlign(),
					1);
		else
			productRow.appendCellChild(new Label(""), 1);

		if (descriptnline.getValue() != null) {
			Label t = new Label("" + descriptnline.getValue());
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}
		m_descriptionList.add(descriptnline.getValue());

		if (segment_ID > 0) {
			MActivity seg = new MActivity(Env.getCtx(), segment_ID, null);
			Label t = new Label("" + seg.getName());
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}
		m_segmentList.add(segment_ID);

//		if (function_ID > 0) {
//			MElementValue funct = new MElementValue(Env.getCtx(), function_ID, null);
//			Label t = new Label("" + funct.getName());
//			productRow.appendCellChild(t, 1);
//		} else {
//			Label t = new Label("");
//			productRow.appendCellChild(t, 1);
//		}
//		functionList.add(function_ID);

		if (dateRequiredField1.getValue() != null) {
			DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			String text = dateFormat.format(dateRequiredField1.getValue());
			Label t = new Label("" + text);
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}
		daterequiredList.add(dateRequiredField1.getValue());

		WNumberEditor rqtyField = new WNumberEditor("rqtyField", false, false, true, DisplayType.Quantity, "");
		productRow.appendCellChild(rqtyField.getComponent(), 1);
		rqtyField.setValue(qty);
		rqtyField.setReadWrite(true);
		rqtyField.addValueChangeListener(this);
		if (rate == null)
			rate = Env.ONE;
		WNumberEditor productEnteredAmt = new WNumberEditor("productEnteredAmt", false, false, true, DisplayType.Amount,
				"");
		// productRow.appendCellChild(productEnteredAmt.getComponent(), 1);
		productEnteredAmt.setValue(rate);
		productEnteredAmt.setReadWrite(true);
		productEnteredAmt.addValueChangeListener(this);

		WNumberEditor tqtyField = new WNumberEditor("tqtyField", false, false, true, DisplayType.Amount, "");

		tqtyField.setValue(rate.multiply(qty));
		tqtyField.setReadWrite(true);
		productRow.appendCellChild(tqtyField.getComponent(), 1);

		m_reqProdList.add(M_Product_ID);
		m_reqQtyList.add(rqtyField);
		m_reqUOMList.add(C_UOM_ID);
		// -/--Ayesha
		m_rateList.add(productEnteredAmt);
		m_ratetotalList.add(tqtyField);

	}

	public void addReqList1() {
		if (EmpListPanel != null) {
			EmpListPanel.getChildren().clear();
		}
		if (LeaveColRow != null) {
			LeaveColRow.getChildren().clear();
		}
		if (productRow != null) {
			productRow.getChildren().clear();
		}

		if (productRows != null) {
			productRows.getChildren().clear();
		}

		/*
		 * grpSelectProd.getChildren().clear(); EmpListPanel.getChildren().clear();
		 * productLayout.getChildren().clear();
		 */

		LeaveColRow = productRows.newRow();
		LeaveColRow.setStyle("border-width:0.1px;background-color :#ADD8E6");

		Label t = new Label("Delete");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("SL No");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Product");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 2);

		t = new Label("Product Code");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t,2);

		t = new Label("Category");
		t.setStyle("font-weight: bold;");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("UOM");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Charge");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t,1);

		t = new Label("Available Qty");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Specification");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Segment");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t, 1);

		t = new Label("Department");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t, 1);

		t = new Label("Date Required");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label(" Qty");
		t.setStyle("font-weight:bold");
		LeaveColRow.appendCellChild(t, 1);

		t = new Label("Rate");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t, 1);

		t = new Label("Amount");
		t.setStyle("font-weight:bold");
		// LeaveColRow.appendCellChild(t, 1);

		grpSelectProd.setVisible(true);
		grpSelectProd.appendChild(EmpListPanel);
		EmpListPanel.appendChild(productLayout);
		EmpListPanel.setStyle("height:98%; width:100%; overflow:auto");

	}

	private void addDisplay1(int sl, int prod_id, int uom_ID, WNumberEditor rqtyField, Checkbox db,
			WNumberEditor ratefield, WNumberEditor tqtyField, int c_charge_ID, int segment_ID, int function_ID,
			String desc, Timestamp date) {
		productRow = productRows.newRow();
		if (sl % 2 == 0)
			productRow.setStyle("border-width:0.1px;background:#F0F8FF");
		else
			productRow.setStyle("border-width:0.1px;background: #F5F5F5");

		productRow.appendCellChild(db, 1);

		Label t1 = new Label("" + sl);
		productRow.appendCellChild(t1, 1);

		if (prod_id > 0) {
			MProduct prod = new MProduct(Env.getCtx(), prod_id, null);
			Label pcode = new Label("" + prod.getValue());
			// productRow.appendCellChild(pcode,2);
			Label pName = new Label("" + prod.getName());
			productRow.appendCellChild(pName, 2);

			productRow.appendCellChild(new Label(prod.getM_Product_Category().getName()), 1);

			MUOM um = new MUOM(Env.getCtx(), uom_ID, null);
			productRow.appendCellChild(new Label("" + um.getUOMSymbol()), 1);
		} else {
			Label pName = new Label("");
			productRow.appendCellChild(pName, 2);

			productRow.appendCellChild(new Label(""), 1);

			MUOM um = new MUOM(Env.getCtx(), uom_ID, null);
			productRow.appendCellChild(new Label(""), 1);
		}
		if (c_charge_ID > 0) {
			MCharge ch = new MCharge(Env.getCtx(), c_charge_ID, null);
			Label cName = new Label("" + ch.getName());
			// productRow.appendCellChild(cName, 1);
		} else {
			Label cName = new Label("");
			// productRow.appendCellChild(cName, 1);
		}
		if (prod_id > 0)
			productRow.appendCellChild(
					new Label("" + getAvlQty(prod_id, m_Warehouse_ID).setScale(2, BigDecimal.ROUND_FLOOR)).rightAlign(),
					1);
		else
			productRow.appendCellChild(new Label(""), 1);

		if (desc != null) {
			Label t = new Label("" + desc);
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}

		if (segment_ID > 0) {
			MActivity seg = new MActivity(Env.getCtx(), segment_ID, null);
			Label t = new Label("" + seg.getName());
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}

//		if (function_ID > 0) {
//			MElementValue funct = new MElementValue(Env.getCtx(), function_ID, null);
//			Label t = new Label("" + funct.getName());
//			productRow.appendCellChild(t, 1);
//		} else {
//			Label t = new Label("");
//			productRow.appendCellChild(t, 1);
//		}

		if (date != null) {
			DateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy");
			String text = dateFormat.format(date);
			Label t = new Label("" + text);
			productRow.appendCellChild(t, 1);
		} else {
			Label t = new Label("");
			productRow.appendCellChild(t, 1);
		}

		productRow.appendCellChild(rqtyField.getComponent(), 1);
		// --Ayesha
		// productRow.appendCellChild(ratefield.getComponent(), 1);
		// end
		// productRow.appendCellChild(tqtyField.getComponent(), 1);
	}

	private BigDecimal getAvlQty(int prod_id, int warehouse_ID) {

		StringBuffer sql = new StringBuffer("");
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		BigDecimal avlQty = Env.ZERO;

		sql.append("SELECT coalesce(sum(s.qtyonhand) ,0)  AS QtyAvailable  " + " FROM  m_warehouse w "
				+ " JOIN M_Locator l ON (l.m_warehouse_ID=w.m_warehouse_ID) "
				+ " JOIN M_Storage s  ON (l.M_Locator_ID=s.M_Locator_ID)" + "WHERE w.AD_Org_ID= " + AD_Org_ID
				+ " AND w.AD_Client_ID= " + AD_Client_ID + " AND s.M_Product_ID =" + prod_id +
				// " AND l.M_Warehouse_ID="+m_Warehouse_ID+
				" and s.qtyonhand > 0 ");
		if (warehouse_ID > 0) {
			sql.append("AND l.M_Warehouse_ID=" + warehouse_ID);
		}

		// System.out.println("checkAvlQty sql.toString()$$$$$$$$$$$$::" +
		// sql.toString());
		log.fine("InvSQL=" + sql.toString());
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				if (rs.getBigDecimal(1) != null)
					avlQty = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}
		return avlQty;

	}

	private void isCheck() {
		if (AD_Org_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Organization.");
			return;
		}

		if (c_doctype_id <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Type.");
			return;
		}

//		if (location_ID <= 0) {
//			FDialog.error(m_WindowNo, form, "Error", "Please Select Location.");
//			return;
//		}

		if (m_Warehouse_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Warehouse.");
			return;
		}
		if (dateDocField.getValue() == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Document Date.");
			return;
		}

		if (priority_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Priority.");
			return;
		}
		if (dateRequiredField.getValue() == null) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Date Required.");
			return;
		}
		if (m_priceList_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select PriceList.");
			return;
		}

		// Date Required Will be ≥ Document Date
		Timestamp dateRequired = (Timestamp) dateRequiredField.getValue();
		Timestamp dateDoc = (Timestamp) dateDocField.getValue();

		String isPeriodOpen = isPeriodOpen(dateDoc);
		if (isPeriodOpen != null && !isPeriodOpen.equals("")) {
			isPeriodOpen = "Period is not opened yet,Can not continue. <br>" + isPeriodOpen;
			FDialog.error(m_WindowNo, form, "Error", isPeriodOpen);
			return;
		}

		dateRequired = Util.removeTime(dateRequired);
		dateDoc = Util.removeTime(dateDoc);

		if (dateRequired.before(dateDoc)) {
			FDialog.error(m_WindowNo, form, "Error", "Date Required should be greater than or equal to Document Date");
			return;
		}
		// end

		if (m_reqProdList != null && m_reqProdList.size() > 0) {

		} else {
			FDialog.error(m_WindowNo, form, "Error", "No Product Line found.");
			return;
		}

		if (parent_M_Product_Category_ID <= 0 && sub_M_Product_Category_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "Please Select Category. ");
			return;
		}

		String req_ids = "";
		String givenMovementList_msg = "<br><br><b><font size=3>Confirm Requisition.</font></b>";
		givenMovementList_msg = givenMovementList_msg + "<br>" + "<table border='1'>" + "<tr>"
				+ "<td BGCOLOR='#C0C0C0'><font size=2>Product</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=2>UOM</font></td>" +
				/// "<td BGCOLOR='#C0C0C0'><font size=1>Charge</font></td>"+
				"<td BGCOLOR='#C0C0C0'><font size=2>Requisition Quantity</font></td>"
				//+ "<td BGCOLOR='#C0C0C0'><font size=2>Rate</font></td>"
				+ "<td BGCOLOR='#C0C0C0'><font size=2>Amount</font></td>" 
				+ "</tr>";

		BigDecimal totalQty = Env.ZERO;
		BigDecimal totalAt = Env.ZERO;
		for (int i = 0; i < m_selectionList.size(); i++) {
			int prod_id = (Integer) m_reqProdList.get(i);
			int uom_ID = (Integer) m_reqUOMList.get(i);
			WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
			BigDecimal qty = (BigDecimal) rqtyField.getValue();

			int charge_ID = (Integer) m_reqChargeList.get(i);

			if (prod_id > 0) {
				MProduct mp = new MProduct(Env.getCtx(), prod_id, null);
				MUOM uom = new MUOM(Env.getCtx(), uom_ID, null);

				if (qty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Qty must be greater than ZERO. Product : " + mp.getValue() + "-" + mp.getName());
					return;
				}else {
					totalQty = totalQty.add(qty);
				}
				// --Ayesha
				WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
				BigDecimal rate = Env.ZERO;
				if (ratefield.getValue() != null)
					rate = (BigDecimal) ratefield.getValue();

				if (rate.compareTo(Env.ZERO) <= 0) {
					// FDialog.error(m_WindowNo, form, "Error",
					// "Rate must be greater than ZERO. Product : " + mp.getValue() + "-" +
					// mp.getName());
					// return;
				}

				BigDecimal tamt = qty.multiply(rate);
				totalAt = totalAt.add(tamt);

				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=2>" + mp.getValue() + "-"
						+ mp.getName() + "</font></td>" + "<td><font size=2>" + uom.getUOMSymbol() + "</font></td>" +
						// "<td><font size=-2> </font></td>" +
						"<td><font size=2>" + qty + "</font>" + "</td>" 
						//+ "<td><font size=2>" + df.format(rate)+ "</font></td>" 
						+ "<td><font size=2>" + df.format(tamt) + "</font></td>" 
						+ "</tr>";

			} else {
				MCharge ch = new MCharge(Env.getCtx(), charge_ID, null);

				if (qty.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error", "Qty must be greater than ZERO. Charge : " + ch.getName());
					return;
				}
				// --Ayesha
				WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
				BigDecimal rate = Env.ZERO;
				if (ratefield.getValue() != null)
					rate = (BigDecimal) ratefield.getValue();
				if (rate.compareTo(Env.ZERO) <= 0) {
					FDialog.error(m_WindowNo, form, "Error",
							"Rate must be greater than ZERO. Charge : " + ch.getName());
					return;
				}

				BigDecimal tamt = qty.multiply(rate);
				totalAt = totalAt.add(tamt);
				givenMovementList_msg = givenMovementList_msg + "" + "<tr>" + "<td><font size=2></font></td>"
						+ "<td><font size=2></font></td>" +
						// "<td><font size=-2>"+ch.getName()+" </font></td>" +
						"<td><font size=2>" + qty + "</font></td>" 
						//+ "<td><font size=2>" + df.format(rate)+ "</font></td>" 
						+ "<td><font size=2>" + df.format(tamt) + "</font></td>" 
						+ "</tr>";
			}
		}

		givenMovementList_msg = givenMovementList_msg + "" + "<tr  BGCOLOR='#33ccff' >"
		// + "<td><font size=2> </font></td>"
		// + "<td><font size=-2> </font></td>" +
		// "<td><font size=-2> </font></td>" +
				+ "<td><font size=-2> </font></td>" + "<td><font size=3> Total</font></td>" + "<td><font size=3>"
				+ df.format(totalQty) + " </font></td>" //+ "</tr>"
				+ "<td><font size=3>" + df.format(totalAt) + " </font></td>" + "</tr>";

		givenMovementList_msg = givenMovementList_msg + "</table>";
		givenMovementList_msg = givenMovementList_msg + "<table>";
		//
		int AD_Process_ID = getAD_Process_ID();
		int AD_Workflow_ID = getAD_WorkFlow_ID();

		if (AD_Process_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_Requisition_WF");
			return;
		}
		if (AD_Workflow_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error", "No Process Found With Name Process_Requisition_WF");
			return;
		}

		int supervisor_ID = getSupervisor_ID(totalAt);
		if (supervisor_ID <= 0) {
			FDialog.error(m_WindowNo, form, "Error",
					"No Supervisor Found For Approval." + "for amount: " + df.format(totalAt));
			return;
		}

		boolean isApproved = false;
		MUser user = new MUser(Env.getCtx(), supervisor_ID, null);
		MRole[] roles = getRoles(supervisor_ID);
		for (int i = 0; i < roles.length; i++) {
			MRole role = roles[i];

			BigDecimal roleAmt = role.getAmtApproval();
			if (roleAmt.compareTo(Env.ZERO) == 1) {
				isApproved = true;
				break;
			}
		}

		if (isApproved == false) {
			FDialog.error(m_WindowNo, form, "Error", "Role Approved Amount not found for supervisor");
			// isEntered = false;
			return;
		}
		//
		try {
			FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

				@Override
				public void onCallback(Boolean result) {
					if (result) {
						cmd_save();
					} else {

					}
				}
			});
		} catch (Exception e) {

		}
	}

	private void cmd_save() {
		// TODO Auto-generated method stub

		Boolean IsCommit = true;
		info = "";
		record_ID = 0;
		String reqNo = "";
		Timestamp DateDoc = (Timestamp) dateDocField.getValue();
		Timestamp DateReq = (Timestamp) dateRequiredField.getValue();

		try {
			trx = Trx.get(Trx.createTrxName("WRequisitionForm"), true);
			// System.out.println("WRequisitionForm.java=====trx.getTrxName()::" +
			// trx.getTrxName());
			// System.out.println("IsTransaction Active: " + trx.isActive());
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
				FDialog.info(m_WindowNo, form, info + "<br>" + "Data Not Save");
				return;
			}

			if (trx.isActive()) {

				MRequisitionExt rq = null;
				if (m_selectionList != null && m_selectionList.size() > 0) {

					MRefList rlist = new MRefList(Env.getCtx(), priority_ID, get_TrxName());

					rq = new MRequisitionExt(Env.getCtx(), 0, get_TrxName());
					rq.setAD_Org_ID(AD_Org_ID);
					rq.setDateDoc(DateDoc);
					rq.setDateRequired(DateReq);
					rq.setM_Warehouse_ID(m_Warehouse_ID);
					rq.setPriorityRule(rlist.getValue());

					if (AD_User_ID == 0)
						rq.setAD_User_ID(1000000);
					else
						rq.setAD_User_ID(AD_User_ID);

					rq.setM_PriceList_ID(m_priceList_ID);
					rq.setC_DocType_ID(c_doctype_id);

					if (descriptn.getValue() != null)
						rq.setDescription(descriptn.getValue());

					// rq.setUser2_ID(location_ID);

					boolean rqSave = rq.save();

					if (!rqSave) {
						info = info + " Requisition Not Saved.";
						IsCommit = false;
					} else {
						reqNo = rq.getDocumentNo();
					}

					int lineNo = 10;
					for (int i = 0; i < m_selectionList.size() && (IsCommit == true); i++) {
						int prod_id = (Integer) m_reqProdList.get(i);
						int uom_ID = (Integer) m_reqUOMList.get(i);
						WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
						// --Ayesha

						WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
						BigDecimal rate = Env.ZERO;
						if (ratefield.getValue() != null)
							rate = (BigDecimal) ratefield.getValue();
						// end

						BigDecimal qty = (BigDecimal) rqtyField.getValue();
						MProduct mp = new MProduct(Env.getCtx(), prod_id, null);

						int c_charge_ID = (Integer) m_reqChargeList.get(i);
						int seg_ID = (Integer) m_segmentList.get(i);
						// int function_ID = (Integer) functionList.get(i);
						String desc = (String) m_descriptionList.get(i);
						Timestamp date = (Timestamp) daterequiredList.get(i);

						MRequisitionLineExt reqLine = new MRequisitionLineExt(rq);

						reqLine.setM_Product_ID(prod_id);
						reqLine.setC_UOM_ID(uom_ID);
						reqLine.setQty(qty);
						reqLine.setLine(lineNo);
						reqLine.setC_Charge_ID(c_charge_ID);
						reqLine.setC_Activity_ID(seg_ID);
						// reqLine.setUser1_ID(function_ID);
						reqLine.setDescription(desc);
						reqLine.setDateRequired(date);
						// --Ayesha
						reqLine.setPriceActual(rate);

						boolean reqLineSave = reqLine.save();

						if (!reqLineSave) {
							info = info + " Requisition Line Not Saved for Product : " + mp.getValue() + " - "
									+ mp.getName();
							IsCommit = false;
						}
						lineNo = lineNo + 10;
					}

					if (IsCommit == true) {

						rq.setDocAction(MRequisitionExt.DOCACTION_Complete);

						int AD_Process_ID = getAD_Process_ID();
						int AD_Workflow_ID = getAD_WorkFlow_ID();

						MWorkflow workFlow = new MWorkflow(Env.getCtx(), AD_Workflow_ID, get_TrxName());

						ProcessInfo pi = new ProcessInfo("", AD_Process_ID, workFlow.getAD_Table_ID(),
								rq.getM_Requisition_ID());
						MWFProcess mprocess = new MWFProcess(workFlow, pi, get_TrxName());

						boolean processed = mprocess.startWork();
						// System.out.println("test--" + mprocess.getState());
						// boolean processed=rq.processIt(rq.DOCACTION_Complete);
						if (processed == false) {
							info = info + "<br><font color=red> @ERROR@ Requisition No : " + reqNo
									+ " can not be completed.</font>";
							IsCommit = false;
						} else {
							// rq.setDocStatus(rq.DOCSTATUS_Completed);
							if (!rq.save()) {
								IsCommit = false;
								info = info + "<br><font color=red> @ERROR@ Requisition No : " + reqNo
										+ " can not be updated.</font>" + "\n" + rq.getProcessMsg();

							} else {
								record_ID = rq.getM_Requisition_ID();
							}

						}
					}

				}

				if (IsCommit) {
					if (m_attachment != null) {

						MAttachmentEntry[] entries = m_attachment.getEntries();
						MAttachment m_attachment1 = new MAttachment(Env.getCtx(), rq.Table_ID, rq.get_ID(),
								get_TrxName()); // 702==M_requisition
						for (int i = 0; i < entries.length; i++) {
							MAttachmentEntry entry = entries[i];
							m_attachment1.addEntry(entry);
						}
						if (!m_attachment1.save()) {
							IsCommit = false;
							info = "Error :Attachment Not Saved";
						} else {
						}

						m_attachment = null;

					}
				}

				if (IsCommit == true) {
					trx.commit();
					info = "Save Successfully. Requisition No : " + reqNo;
					info = info + "<br>" + "<font color=blue face=verdana>Make sure your printer is ready."
							+ "</font><br><font size=2 face=verdana></n>";

					// FDialog.info(m_WindowNo, form, "Message", info);
					// SessionManager.getAppDesktop().closeActiveWindow();

					try {
						FDialog.ask(m_WindowNo, form, "", info, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {
									printReport(record_ID, "Purchase Requisition");
								} else {

								}
								clearAll();
							}
						});
					} catch (Exception e) {

					}
				} else {
					// System.out.println(":========Transaction rollbacking start=============");
					try {
						trx.rollback();
						info = info + " Transaction Rolled Back.Could not save.";
						FDialog.error(m_WindowNo, form, "Message", info);
					} catch (Exception e1) {
						// System.out.println("trx Rollback Excep" + e1.getMessage());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			try {
				trx.rollback();
				info = info + " Transaction Rolled Back.Could not save.";
				FDialog.error(m_WindowNo, form, "Message", info);
			} catch (Exception e1) {
				// System.out.println("trx Rollback Excep" + e1.getMessage());
			}
			// System.out.println("trx Rollback Excep" + e.getMessage());
		} finally {
			if (trx != null) {
				trx.close();
				trx = null;
			}
		}
	}

	private String m_trxName = null;

	public void set_TrxName(String trxName) {
		m_trxName = trxName;
	} // setTrx

	public String get_TrxName() {
		return m_trxName;
	} // getTrx

	private int getSupervisor_ID(BigDecimal totalAt) {
		int supervisor_ID = 0;
		String sql = "SELECT supervisor_ID FROM T_DocWiseSupervisor " + " WHERE AD_User_ID= " + AD_User_ID
				+ " AND C_Doctype_ID=" + c_doctype_id + "  and " + totalAt + " between limit_minamt and limit_maxamt ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				supervisor_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return supervisor_ID;
	}

	private int getAD_Process_ID() {
		int AD_Process_ID = 0;
		String sql = " SELECT AD_Process_ID FROM AD_Process WHERE name = 'Process_Requisition_WF' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_Process_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_Process_ID;
	}

	private int getAD_WorkFlow_ID() {
		int AD_WorkFlow_ID = 0;
		String sql = " SELECT AD_WorkFlow_ID FROM AD_WorkFlow WHERE name = 'Process_Requisition_WF' ";
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql.toString(), null);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				AD_WorkFlow_ID = rs.getInt(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException e) {
			log.log(Level.SEVERE, sql.toString(), e);
		}

		return AD_WorkFlow_ID;
	}

	private void cmd_selection(Object source) {
		// TODO Auto-generated method stub

		for (int i = 0; i < m_selectionList.size(); i++) {
			if (source == m_selectionList.get(i)) {
				boolean selected = isSelectionSelected(source);
				// System.out.println(selected);
				if (selected == true) {
					String givenMovementList_msg = "<font color=blue face=verdana> Do You Want To Delete ??</font>";

					int loc = i;
					try {
						FDialog.ask(m_WindowNo, form, "", givenMovementList_msg, new Callback<Boolean>() {

							@Override
							public void onCallback(Boolean result) {
								if (result) {

									m_selectionList.remove(loc);
									m_reqProdList.remove(loc);
									m_reqQtyList.remove(loc);
									m_reqUOMList.remove(loc);
									m_rateList.remove(loc);// --Ayesha
									m_ratetotalList.remove(loc);
									m_descriptionList.remove(loc);
									m_segmentList.remove(loc);
									// functionList.remove(loc);
									daterequiredList.remove(loc);
									m_reqChargeList.remove(loc);

									addReqList1();
									BigDecimal total = Env.ZERO;// --Ayesha
									for (int j = 0; j < m_selectionList.size(); j++) {
										int sl = j + 1;
										int prod_id = (Integer) m_reqProdList.get(j);
										int uom_ID = (Integer) m_reqUOMList.get(j);
										WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(j);
										WNumberEditor ratefield = (WNumberEditor) m_rateList.get(j);// --Ayesha
										WNumberEditor tqtyField = (WNumberEditor) m_ratetotalList.get(j);
										Checkbox db = (Checkbox) m_selectionList.get(j);

										// --Ayesha
										BigDecimal rate = new BigDecimal(ratefield.getValue() + "");
										BigDecimal qty2 = (BigDecimal) rqtyField.getValue();
										total = total.add(rate.multiply(qty2));
										// end
										int c_charge_ID = (Integer) m_reqChargeList.get(j);
										int seg_ID = (Integer) m_segmentList.get(j);
										// int function_ID = (Integer) functionList.get(j);
										String desc = (String) m_descriptionList.get(j);
										Timestamp date = (Timestamp) daterequiredList.get(j);

										addDisplay1(sl, prod_id, uom_ID, rqtyField, db, ratefield, tqtyField,
												c_charge_ID, seg_ID, function_ID, desc, date);// --Ayesha
									}
									// ---Ayesha
									totField.setValue(total.toString());

								} else {
									Checkbox db = (Checkbox) m_selectionList.get(loc);
									db.setSelected(false);
								}
								addTotal();
							}
						});
					} catch (Exception e) {

					}
				}

			}
		}

	}

	private void clearAll() {
		M_Product_ID = 0;
		C_UOM_ID = 0;
		// productSearch.setValue(null);
		uomField.setValue(null);
		qtyField.setValue(null);
		avlQtyField.setValue("");
		addReqList();
		totField.setValue("");
		addTotal();

		// docTypeField.setValue(null);
		// c_doctype_id=0;

		locationField.setValue(null);
		location_ID = 0;

		priorityField.setValue(null);
		priority_ID = 0;

		m_attachment = null;
		// bFile.setLabel("Select File to Attachment");//Msg.getMsg(Env.getCtx(),
		// "FileImportFile"));
		bFile.setLabel("Attachment");// Msg.getMsg(Env.getCtx(), "FileImportFile"));

		descriptn.setValue("");

	}

	/**
	 * Is Selection Selected
	 * 
	 * @param source CheckBox or RadioButton
	 * @return true if selected
	 */

	private boolean isSelectionSelected(Object source) {
		boolean retValue = false;

		if (source instanceof Checkbox)
			retValue = ((Checkbox) source).isChecked();
		else if (source instanceof Radio)
			retValue = ((Radio) source).isChecked();
		else
			log.log(Level.SEVERE, "Not valid - " + source);

		return retValue;
	} // isSelected

	// ==Ayesha
	private void addProductlistToPanel(int Product_ID) {
		// if(value !=null)
		// {
		M_Product_ID = Product_ID;
		MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
		uomField.setValue("");
		if (mp.getC_UOM_ID() > 0) {
			MUOM mpu = new MUOM(Env.getCtx(), mp.getC_UOM_ID(), null);
			C_UOM_ID = mp.getC_UOM_ID();
			uomField.setValue(mpu.getUOMSymbol());

		}
		/*
		 * uomField.removeAllItems(); C_UOM_ID=0; KeyNamePair[] uomPair =
		 * getUOM(M_Product_ID); for (int i = 0; i < uomPair.length; i++) {
		 * uomField.appendItem(uomPair[i].getName(), uomPair[i]); if(uomPair[i].getKey()
		 * == mp.getC_UOM_ID()) { uomField.setSelectedIndex(i);
		 * C_UOM_ID=uomPair[i].getKey(); } }
		 */
		qtyField.getComponent().getDecimalbox().setFocus(true);
		avlQtyField.setValue("" + getAvlQty(M_Product_ID, m_Warehouse_ID).setScale(2, BigDecimal.ROUND_FLOOR));

		BigDecimal rate = getRate(M_Product_ID, AD_Org_ID);
		String amt = df.format(rate.setScale(2, BigDecimal.ROUND_HALF_UP));
		priceField.setValue(amt);

		// }

		// addProductbtn.setLabel("Select Product");
	}

	private void displayselectedproduct(ArrayList productList) {
		for (int i = 0; i < productList.size(); i++) {
			Vector line = (Vector) productList.get(i);
			Integer M_Product_ID = Integer.valueOf(line.get(0) + "").intValue();

			if (m_reqProdList.contains(M_Product_ID))
				continue;

			MProduct mp = new MProduct(Env.getCtx(), M_Product_ID, null);
			if (m_selectionList != null && m_selectionList.size() > 0) {
				int sl = m_selectionList.size() + 1;
				addDisplay(sl, Env.ZERO, M_Product_ID, mp.getC_UOM_ID(), Env.ZERO, 0, 0, 0);
			} else {
				addReqList();
				addDisplay(1, Env.ZERO, M_Product_ID, mp.getC_UOM_ID(), Env.ZERO, 0, 0, 0);
			}
		}
	}

	private ProcessInfo m_pi = null;
	private int m_AD_Process_ID;
	private String m_Name = null;
	Trx trx1 = null;
	String trxName = Trx.createTrxName("printreport");

	public boolean printReport(int record_ID, String reportname) {
		//
		m_AD_Process_ID = 0;
		m_Name = null;
		String sql = "SELECT Name, Description, Help, IsReport, ShowHelp,AD_Process_ID " + "FROM AD_Process "
				+ "WHERE Name='" + reportname + "'";
		;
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
		// //System.out.println("test: ID: printed "+m_Name);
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
			para.setParameterName("DocNO");
			// para.setP_Number(new BigDecimal(T_ProductionOrder_Trx_ID));
			// para.setP_String(documentno);
			// para.setInfo(documentno);
			// para.setP_String(documentno);
			// para.setInfo(M_Movement_ID);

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
		m_pi.setRecord_ID(record_ID);

		int ii = Env.getContextAsInt(Env.getCtx(), m_WindowNo, "AD_PInstance_ID");
		int AD_Client_ID = Env.getContextAsInt(Env.getCtx(), "#AD_Client_ID");
		ReportStarter pp = new ReportStarter();
		trx1 = null;
		trx1 = Trx.get(Trx.createTrxName(trxName), true);
		pp.startProcess(Env.getCtx(), m_pi, trx1);
		trx1.commit();
		trx1.close();
		// //System.out.println("test: ID: printed ");
		return true;
	} // init

	private KeyNamePair[] getActivity() {
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());

//		boolean isaccess = false;
//		String sql1 = "select C_Activity_ID from T_Segment " + "where isactive ='Y' and ad_user_id=" + AD_User_ID
//				+ " and ad_org_ID = " + AD_Org_ID;
//		PreparedStatement pstmt1 = null;
//		ResultSet rs1 = null;
//		try {
//			pstmt1 = DB.prepareStatement(sql1, null);
//			// pstmt1.setInt(1, org.getKey());
//			rs1 = pstmt1.executeQuery();
//
//			if (rs1.next()) {
//				isaccess = true;
//
//			}
//			rs1.close();
//			pstmt1.close();
//
//		} catch (SQLException ex) {
//			log.log(Level.SEVERE, "getWarehouses", ex);
//		} finally {
//			DB.close(rs1, pstmt1);
//			rs1 = null;
//			pstmt1 = null;
//		}
//
		String extq = "";
//		if (isaccess) {
//
//			extq = " and C_Activity_ID in( select C_Activity_ID  " + "      from  T_Segment where  isactive ='Y' "
//					+ "and AD_User_ID =    " + AD_User_ID + " and ad_org_ID = " + AD_Org_ID + " ) ";
//		}

		String sql = "" + "SELECT C_Activity_ID,value||' - '||name   FROM  C_Activity  "
				+ " WHERE  isActive='Y' and AD_Client_ID=" + AD_Client_ID + " and (AD_Org_ID = " + AD_Org_ID
				+ " or AD_Org_ID=0)" + extq + " ORDER BY value,name";

		return DB.getKeyNamePairs(sql, true);
	}

	private void addTotal() {
		totalAmt = Env.ZERO;
		totalrate = Env.ZERO;
		totalQty = Env.ZERO;

		for (int i = 0; i < m_selectionList.size(); i++) {
			int prod_id = (Integer) m_reqProdList.get(i);
			int uom_ID = (Integer) m_reqUOMList.get(i);
			WNumberEditor rqtyField = (WNumberEditor) m_reqQtyList.get(i);
			BigDecimal qty = (BigDecimal) rqtyField.getValue();

			MProduct mp = new MProduct(Env.getCtx(), prod_id, null);
			MUOM uom = new MUOM(Env.getCtx(), uom_ID, null);

			if (qty.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Qty must be greater than ZERO. Product : " + mp.getValue() + "-" + mp.getName());
				return;
			}
			totalQty = totalQty.add(qty);

			// --Ayesha
			WNumberEditor ratefield = (WNumberEditor) m_rateList.get(i);
			BigDecimal rate = Env.ZERO;
			if (ratefield.getValue() != null)
				rate = (BigDecimal) ratefield.getValue();

			if (rate.compareTo(Env.ZERO) <= 0) {
				FDialog.error(m_WindowNo, form, "Error",
						"Rate must be greater than ZERO. Product : " + mp.getValue() + "-" + mp.getName());
				return;
			}
			totalrate = totalrate.add(rate);

			BigDecimal tamt = qty.multiply(rate);
			totalAmt = totalAmt.add(tamt);
		}

		TotalrateField.setValue(df.format(totalrate));
		TotalAmtField.setValue("" + df.format(totalAmt));
		TotalQtyField.setValue("" + totalQty.setScale(2, BigDecimal.ROUND_HALF_UP));
	}

	// --Ayesha for checking role amount of supervisor @ 01dec2020
	private MRole[] getRoles(int supervisor_id) {
		MRole[] m_roles = null;
		ArrayList<MRole> list = new ArrayList<MRole>();
		String sql = " SELECT * FROM AD_Role r WHERE r.IsActive='Y' AND r.AD_Role_ID in "
				+ " (SELECT AD_Role_ID FROM AD_User_Roles ur WHERE   ur.IsActive='Y' AND ur.AD_User_ID=" + supervisor_id
				+ ")";

		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {

			pstmt = DB.prepareStatement(sql, null);
			rs = pstmt.executeQuery();
			while (rs.next())
				list.add(new MRole(Env.getCtx(), rs, null));
		} catch (Exception e) {
			log.log(Level.SEVERE, sql, e);
		} finally {
			DB.close(rs, pstmt);
			rs = null;
			pstmt = null;
		}
		//
		m_roles = new MRole[list.size()];
		list.toArray(m_roles);
		return m_roles;

	}

	private void processUploadMedia(Media media) {
		String fileName = media.getName();
		log.config(fileName);
		if (m_attachment == null) {
			m_attachment = new MAttachment(Env.getCtx(), 702, 0, null); // 702==M_requisition
		}
		m_attachment.addEntry(fileName, getMediaData(media));
		bFile.setLabel(media.getName());

		/// attachmentlist.add(m_attachment);
	}

	private byte[] getMediaData(Media media) {
		byte[] bytes = null;

		try {

			if (media.inMemory())
				bytes = media.isBinary() ? media.getByteData()
						: media.getStringData().getBytes(getCharset(media.getContentType()));
			else {
				InputStream is = media.getStreamData();
				ByteArrayOutputStream baos = new ByteArrayOutputStream();
				byte[] buf = new byte[1000];
				int byteread = 0;

				while ((byteread = is.read(buf)) != -1)
					baos.write(buf, 0, byteread);

				bytes = baos.toByteArray();
			}
		} catch (IOException e) {
			log.log(Level.SEVERE, e.getLocalizedMessage(), e);
			throw new IllegalStateException(e.getLocalizedMessage());
		}

		return bytes;
	}

	static private String getCharset(String contentType) {
		if (contentType != null) {
			int j = contentType.indexOf("charset=");
			if (j >= 0) {
				String cs = contentType.substring(j + 8).trim();
				if (cs.length() > 0)
					return cs;
			}
		}
		return "UTF-8";
	}

	private BigDecimal getRatefromPO(int prod_id, int ad_org_id) {

//	    String sql = "SELECT costingmethod FROM M_Product_Acct WHERE isActive = 'Y' AND M_Product_ID = ?";
//	    String costingmethod = "";
//	    PreparedStatement pstmt = null;
//	    ResultSet rs = null;
//	    BigDecimal rate = Env.ZERO;
//
//	    try {
//	        pstmt = DB.prepareStatement(sql, null);
//	        pstmt.setInt(1, prod_id);
//	        rs = pstmt.executeQuery();
//	        if (rs.next()) {
//	            costingmethod = rs.getString(1);
//	        }
//	    } catch (SQLException e) {
//	        log.log(Level.SEVERE, sql, e);
//	        return null;
//	    } finally {
//	        DB.close(rs, pstmt);
//	        rs = null; pstmt = null;
//	    }
//
//	    PreparedStatement ps = null;
//	    ResultSet rs2 = null;
//
//	    if (costingmethod != null && costingmethod.equals("A")) {
//	        String sql2 = "SELECT SUM(c.CurrentCostPrice), SUM(c.CurrentCostPriceLL) " +
//	                      "FROM M_Cost c " +
//	                      "LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID) " +
//	                      "WHERE ce.CostingMethod = ? AND c.m_product_id = ? AND c.ad_org_id = ?";
//	        try {
//	            ps = DB.prepareStatement(sql2, null);
//	            ps.setString(1, costingmethod);
//	            ps.setInt(2, prod_id);
//	            ps.setInt(3, ad_org_id);
//	            rs2 = ps.executeQuery();
//	            if (rs2.next()) {
//	                rate = rs2.getBigDecimal(1);
//	                //return rate != null ? rate : BigDecimal.ZERO;
//	            }
//	        } catch (SQLException e) {
//	            log.log(Level.SEVERE, sql2, e);
//	            return null;
//	        } finally {
//	            DB.close(rs2, ps);
//	            rs2 = null; ps = null;
//	        }
//
//	    } else {
//	        String sql3 = "SELECT SUM(c.CurrentCostPrice), SUM(c.CurrentCostPriceLL) " +
//	                      "FROM M_Cost c " +
//	                      "LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID) " +
//	                      "WHERE ce.CostingMethod <> 'A' AND c.m_product_id = ? AND c.ad_org_id = ?";
//	        try {
//	            ps = DB.prepareStatement(sql3, null);
//	            ps.setInt(1, prod_id);
//	            ps.setInt(2, ad_org_id);
//	            rs2 = ps.executeQuery();
//	            if (rs2.next()) {
//	                BigDecimal totalCost   = rs2.getBigDecimal(1);
//	                BigDecimal totalCostLL = rs2.getBigDecimal(2);
//	                if (totalCost == null)   totalCost   = BigDecimal.ZERO;
//	                if (totalCostLL == null) totalCostLL = BigDecimal.ZERO;
//	                rate = totalCost.add(totalCostLL);
//	            }
//	        } catch (SQLException e) {
//	            log.log(Level.SEVERE, sql3, e);
//	            rate = null;
//	        } finally {
//	            DB.close(rs2, ps);
//	            rs2 = null; ps = null;
//	        }
//	    }	
	    
		String costingmethod = "A";
	    PreparedStatement ps = null;
	    ResultSet rs = null;
	    BigDecimal rate = Env.ZERO;
	    
	    String sql2 = "SELECT SUM(c.CurrentCostPrice), SUM(c.CurrentCostPriceLL) " +
                "FROM M_Cost c " +
                "LEFT JOIN M_CostElement ce ON (c.M_CostElement_ID = ce.M_CostElement_ID) " +
                "WHERE ce.CostingMethod = ? AND c.m_product_id = ? AND c.ad_org_id = ?";
	  try {
	      ps = DB.prepareStatement(sql2, null);
	      ps.setString(1, costingmethod);
	      ps.setInt(2, prod_id);
	      ps.setInt(3, ad_org_id);
	      rs = ps.executeQuery();
	      if (rs.next()) {
	          rate = rs.getBigDecimal(1);
	      }
	  } catch (SQLException e) {
	      log.log(Level.SEVERE, sql2, e);	     
	  } finally {
	      DB.close(rs, ps);
	      rs = null; ps = null;
	  }
	    return rate;
	}//getRatefromPO
	
	private BigDecimal getRatefromPO2(int M_Product_ID, int AD_Org_ID) {

		BigDecimal rate = Env.ZERO;
		int AD_Client_ID = Env.getAD_Client_ID(Env.getCtx());
		String sqlExt1 = "";

		/*
		 * String sql = "select pricestd from M_ProductPrice " +
		 * " Where AD_Client_ID = " +AD_Client_ID+ //" AND  AD_Org_ID = "+AD_Org_ID +
		 * " AND M_Product_ID = "+M_Product_ID
		 * +" AND M_ProductPrice_ID = "+m_priceList_ID ;
		 */

		String sql = " select \n" + "	coalesce (co.priceentered ,0)\n" + "from \n" + "	c_orderline co \n"
				+ "	join c_order co2 on(co.c_order_id = co2.c_order_id)\n" + "where \n" + "	co.m_product_id  = "
				+ M_Product_ID + " and co.ad_org_id = " + AD_Org_ID + "  and co.isactive ='Y'\n"
				+ "	and co2.docstatus in('CO','CL')  \n" + "order by \n" + "	co2.c_order_id desc \n"
				+ "fetch first row only ";

		log.fine("rateSql=" + sql.toString());
		Boolean conf = false;
		try {
			PreparedStatement pstmt = DB.prepareStatement(sql, null);
			ResultSet rs = pstmt.executeQuery();
			if (rs.next()) {
				rate = rs.getBigDecimal(1);
			}
			rs.close();
			pstmt.close();
		} catch (SQLException ex) {
			log.log(Level.SEVERE, sql.toString(), ex);
		}
		return rate;
	}

	private String isPeriodOpen(Timestamp DateTrx) // throws Exception
	{
		String isPeriodOpen = "";
		if (!MPeriod.isOpen(Env.getCtx(), DateTrx, MDocType.DOCBASETYPE_MaterialMovement)) {
			isPeriodOpen = "Error : PeriodClosed ";
		}
		return isPeriodOpen;
	}

}