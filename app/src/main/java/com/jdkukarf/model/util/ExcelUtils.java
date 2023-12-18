package com.jdkukarf.model.util;

import android.content.Context;
import android.media.MediaScannerConnection;
import android.net.Uri;

import com.jdkukarf.model.entity.InventoryExcelEntity;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.WorkbookUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;


import static org.apache.poi.ss.usermodel.CellStyle.ALIGN_CENTER;
import static org.apache.poi.ss.usermodel.CellStyle.ALIGN_LEFT;

public class ExcelUtils {
    private static CellStyle cellStyle;//其他
    private static CellStyle cellStyleTitle;//标题居中
    Workbook workbook;

    public static void saveExcel(Context context, String url, String sheetName, String[] title, List<InventoryExcelEntity> datas) {
        try {
            String fileType = url.substring(url.lastIndexOf("."));

            File file = new File(url);
            boolean fileExist = file.exists();
            Uri uri;
            FileInputStream fis = null;
            if (fileExist) {
                fis = new FileInputStream(file);
            }

            Workbook workbook;
            switch (fileType) {
                case ".xlsx":
                    if (fileExist) {
                        workbook = new XSSFWorkbook(fis);
                    } else {
                        workbook = new XSSFWorkbook();
                    }
                    break;
                case ".xls":
                    if (fileExist) {
                        workbook = new HSSFWorkbook(fis);
                    } else {
                        workbook = new HSSFWorkbook();
                    }
                    break;
                default:
                    workbook = null;
                    break;
            }

            List<InventoryExcelEntity> allDatas = new ArrayList<>();

            int size = title != null ? title.length : 0;

            if (!fileExist) {
                InventoryExcelEntity inventoryExcelEntity = new InventoryExcelEntity();
                if (title != null && title.length > 0) {
                    for (int pos = 0; pos < size; pos++) {
                        if (pos == 0) {
                            inventoryExcelEntity.setGoods(title[pos]);
                        } else if (pos == 1) {
                            inventoryExcelEntity.setLocation(title[pos]);
                        } else if (pos == 2) {
                            inventoryExcelEntity.setDate(title[pos]);
                        } else if (pos == 3) {
                            inventoryExcelEntity.setBarCode(title[pos]);
                        }
                    }
                }
                allDatas.add(inventoryExcelEntity);
            }

            allDatas.addAll(datas);

            if (workbook != null) {

                CellStyle cellStyle = workbook.createCellStyle();
                cellStyle.setAlignment(ALIGN_LEFT);
                ExcelUtils.cellStyle = cellStyle;
                CellStyle cellStyleTitle = workbook.createCellStyle();
                cellStyleTitle.setAlignment(ALIGN_CENTER);
                ExcelUtils.cellStyleTitle = cellStyleTitle;

                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    sheet = workbook.createSheet(WorkbookUtil.createSafeSheetName(sheetName));
                }

                Cell cell;

                int totalLine = sheet.getLastRowNum() > 0 ? sheet.getLastRowNum() + 1 : sheet.getLastRowNum();

                for (int i = 0; i < allDatas.size(); i++) {
                    Row row = sheet.createRow(totalLine + i);
                    InventoryExcelEntity item = allDatas.get(i);
                    for (int j = 0; j < size; j++) {
                        cell = row.createCell(j);
                        if (j == 0) {
                            cell.setCellValue(item.getGoods());
                        } else if (j == 1) {
                            cell.setCellValue(item.getLocation());
                        } else if (j == 2) {
                            cell.setCellValue(item.getDate());
                        } else if (j == 3) {
                            cell.setCellValue(item.getBarCode());
                        }

                        String cellValue = cell.getStringCellValue();

                        sheet.setColumnWidth(j, Math.max(sheet.getColumnWidth(j), cellValue.length() * 256));
                        cell.setCellStyle(ExcelUtils.cellStyle);

                        if (totalLine == 0 && i == 0) {
                            cell.setCellStyle(ExcelUtils.cellStyleTitle);
                        }
                    }
                    System.out.println(item.toString() + "\n");


                }
            }


            if (!fileExist) {
                file.createNewFile();
            }
            uri = Uri.fromFile(file);
            OutputStream outputStream = context.getContentResolver().openOutputStream(uri);
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close();
            MediaScannerConnection.scanFile(context, new String[]{file.getAbsolutePath()}, null, null);
//            notifySystemToScan(uri);
        } catch (IOException e) {
            e.printStackTrace();
        }


    }

    public static List<InventoryExcelEntity> getExcel(String url, String sheetName) {
        List<InventoryExcelEntity> datas = new ArrayList<>();
        try {
            String fileType = url.substring(url.lastIndexOf("."));

            File file = new File(url);
            boolean fileExist = file.exists();
            Uri uri;
            FileInputStream fis = null;
            if (!fileExist) {
                return datas;
            }

            fis = new FileInputStream(file);

            Workbook workbook;
            switch (fileType) {
                case ".xlsx":
                    workbook = new XSSFWorkbook(fis);
                    break;
                case ".xls":
                    workbook = new HSSFWorkbook(fis);
                    break;
                default:
                    workbook = null;
                    break;
            }

            if (workbook == null) {
                return datas;
            }


            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                return datas;
            }

            int totalLine = sheet.getLastRowNum();//行数

            Row row = sheet.getRow(0);
            int physicalNumberOfCells = row.getPhysicalNumberOfCells();//根据标题获取列数

            Cell cell;
            for (int i = 1; i < totalLine; i++) {//不获取标题
                Row row1 = sheet.getRow(i);
                InventoryExcelEntity item = new InventoryExcelEntity();
                for (int j = 0; j < physicalNumberOfCells; j++) {
                    cell = row1.getCell(j);
                    if (j == 0) {
                        item.setGoods(cell.getStringCellValue());
                    } else if (j == 1) {
                        item.setLocation(cell.getStringCellValue());
                    } else if (j == 2) {
                        item.setDate(cell.getStringCellValue());
                    } else if (j == 3) {
                        item.setBarCode(cell.getStringCellValue());
                    }
                }
                datas.add(item);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return datas;
    }


}
