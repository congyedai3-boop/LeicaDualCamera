Java

package com.x9uprobe;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.params.StreamConfigurationMap;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Set;

public class ProbeActivity extends Activity {

    private TextView resultView;
    private final StringBuilder report = new StringBuilder();

    private static final int CAMERA_PERMISSION_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        resultView = new TextView(this);
        resultView.setTextSize(13);
        resultView.setPadding(24, 24, 24, 24);
        resultView.setTextColor(0xFF202020);
        resultView.setGravity(Gravity.START);

        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(resultView);
        setContentView(scrollView);

        if (checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST
            );
        } else {
            inspectCameras();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults) {
        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                inspectCameras();
            } else {
                resultView.setText("需要相机权限才能读取 Camera2 硬件信息。");
            }
        }
    }

    private void add(String text) {
        report.append(text).append("\n");
        resultView.setText(report.toString());
    }

    private String facingName(Integer facing) {
        if (facing == null) return "未知";
        switch (facing) {
            case CameraCharacteristics.LENS_FACING_BACK:
                return "后置";
            case CameraCharacteristics.LENS_FACING_FRONT:
                return "前置";
            case CameraCharacteristics.LENS_FACING_EXTERNAL:
                return "外接";
            default:
                return "未知";
        }
    }

    private String hardwareLevelName(Integer level) {
        if (level == null) return "未知";
        switch (level) {
            case CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY:
                return "LEGACY";
            case CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED:
                return "LIMITED";
            case CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL:
                return "FULL";
            case CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3:
                return "LEVEL_3";
            default:
                return "其他";
        }
    }

    private void inspectCameras() {
        report.setLength(0);
        add("LeicaDualCamera - Camera2 硬件探测");
        add("Android: " + Build.VERSION.RELEASE);
        add("API: " + Build.VERSION.SDK_INT);
        add("--------------------------------");

        try {
            CameraManager manager =
                    (CameraManager) getSystemService(Context.CAMERA_SERVICE);

            String[] cameraIds = manager.getCameraIdList();
            add("摄像头数量: " + cameraIds.length);

            for (String id : cameraIds) {
                add("");
                add("========== Camera ID: " + id + " ==========");

                CameraCharacteristics c =
                        manager.getCameraCharacteristics(id);

                add("方向: " + facingName(
                        c.get(CameraCharacteristics.LENS_FACING)));

                add("硬件等级: " + hardwareLevelName(
                        c.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)));

                int[] capabilities =
                        c.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES);

                boolean raw = false;
                boolean manualSensor = false;
                boolean manualPost = false;
                boolean logicalMulti = false;

                if (capabilities != null) {
                    for (int cap : capabilities) {
                        if (cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_RAW)
                            raw = true;
                        if (cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_SENSOR)
                            manualSensor = true;
                        if (cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_MANUAL_POST_PROCESSING)
                            manualPost = true;

                        if (Build.VERSION.SDK_INT >= 28
                                && cap == CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA)
                            logicalMulti = true;
                    }
                }

                add("支持 RAW: " + raw);
                add("支持手动传感器: " + manualSensor);
                add("支持手动后处理: " + manualPost);
                add("逻辑多摄: " + logicalMulti);

                float[] focalLengths =
                        c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS);
                add("焦距(mm): " + arrayToString(focalLengths));

                float[] apertures =
                        c.get(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES);
                add("光圈: " + arrayToString(apertures));

                android.util.SizeF sensorSize =
                        c.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE);
                add("传感器尺寸(mm): " + sensorSize);

                Integer cfa =
                        c.get(CameraCharacteristics.SENSOR_INFO_COLOR_FILTER_ARRANGEMENT);
                add("CFA: " + cfa);

                android.util.Range<Integer> iso =
                        c.get(CameraCharacteristics.SENSOR_INFO_SENSITIVITY_RANGE);
                add("ISO 范围: " + iso);

                android.util.Range<Long> exposure =
                        c.get(CameraCharacteristics.SENSOR_INFO_EXPOSURE_TIME_RANGE);
                add("曝光时间范围(ns): " + exposure);

                StreamConfigurationMap map =
                        c.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP);

                if (map != null) {
                    add("RAW_SENSOR 尺寸:");
                    android.util.Size[] rawSizes =
                            map.getOutputSizes(ImageFormat.RAW_SENSOR);

                    if (rawSizes != null) {
                        for (android.util.Size size : rawSizes) {
                            add("  " + size.getWidth() + " x " + size.getHeight());
                        }
                    } else {
                        add("  无");
                    }

                    add("JPEG 尺寸:");
                    android.util.Size[] jpegSizes =
                            map.getOutputSizes(ImageFormat.JPEG);

                    if (jpegSizes != null) {
                        for (android.util.Size size : jpegSizes) {
                            add("  " + size.getWidth() + " x " + size.getHeight());
                        }
                    }
                } else {
                    add("StreamConfigurationMap: 不可用");
                }

                if (Build.VERSION.SDK_INT >= 28) {
                    Set<String> physicalIds = c.getPhysicalCameraIds();
                    add("物理摄像头 ID: " + physicalIds);
                }
            }

            add("");
            add("========== 探测结束 ==========");

        } catch (Exception e) {
            add("探测失败: " + e.getClass().getSimpleName());
            add("原因: " + e.getMessage());
        }
    }

    private String arrayToString(float[] values) {
        if (values == null) return "无";
        StringBuilder text = new StringBuilder();
        for (float value : values) {
            if (text.length() > 0) text.append(", ");
            text.append(value);
        }
        return text.toString();
    }
}
