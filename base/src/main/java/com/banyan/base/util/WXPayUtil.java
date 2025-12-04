package com.banyan.base.util;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import com.tencent.mm.opensdk.modelpay.PayReq;
import com.tencent.mm.opensdk.openapi.IWXAPI;
import com.tencent.mm.opensdk.openapi.WXAPIFactory;

/**
 * 微信支付工具类
 * 用于处理微信支付相关操作，包含参数验证和错误处理
 */
public class WXPayUtil {
    private static final String TAG = "WXPayUtil";
    
    /**
     * 检查微信是否安装
     */
    public static boolean isWXAppInstalled(Context context, String appId) {
        IWXAPI api = WXAPIFactory.createWXAPI(context, appId);
        return api.isWXAppInstalled();
    }
    
    /**
     * 检查微信是否支持支付
     */
    public static boolean isWXAppSupportAPI(Context context, String appId) {
        IWXAPI api = WXAPIFactory.createWXAPI(context, appId);
        return api.isWXAppSupportAPI();
    }
    
    /**
     * 验证支付参数
     * @return 错误信息，如果返回null表示参数有效
     */
    public static String validatePayParams(PayReq req) {
        if (req == null) {
            return "PayReq对象为空";
        }
        
        if (TextUtils.isEmpty(req.appId)) {
            return "appId不能为空";
        }
        
        if (TextUtils.isEmpty(req.partnerId)) {
            return "partnerId不能为空";
        }
        
        // 关键：prepayId不能为空
        if (TextUtils.isEmpty(req.prepayId)) {
            return "prepayId不能为空！这是导致无法拉起微信的主要原因";
        }
        
        if (TextUtils.isEmpty(req.nonceStr)) {
            return "nonceStr不能为空";
        }
        
        if (TextUtils.isEmpty(req.timeStamp)) {
            return "timeStamp不能为空";
        }
        
        if (TextUtils.isEmpty(req.packageValue)) {
            return "packageValue不能为空";
        }
        
        // 检查packageValue格式
        // 新版本微信SDK中，packageValue应该是 "Sign=WXPay"
        // 但prepayId必须单独设置，不能为空
        if (!"Sign=WXPay".equals(req.packageValue)) {
            Log.w(TAG, "packageValue格式可能不正确，应该是 'Sign=WXPay'，当前值: " + req.packageValue);
        }
        
        if (TextUtils.isEmpty(req.sign)) {
            return "sign不能为空";
        }
        
        return null; // 参数有效
    }
    
    /**
     * 发送支付请求（带完整错误处理）
     * @param context 上下文
     * @param appId 微信AppId
     * @param req 支付请求对象
     * @return 是否成功发送请求
     */
    public static boolean sendPayRequest(Context context, String appId, PayReq req) {
        // 1. 验证参数
        String errorMsg = validatePayParams(req);
        if (errorMsg != null) {
            Log.e(TAG, "参数验证失败: " + errorMsg);
            ToastUtils.show(context, "支付参数错误: " + errorMsg);
            return false;
        }
        
        // 2. 创建API实例
        IWXAPI api = WXAPIFactory.createWXAPI(context, appId);
        if (api == null) {
            Log.e(TAG, "IWXAPI创建失败");
            ToastUtils.show(context, "微信API初始化失败");
            return false;
        }
        
        // 3. 注册到微信
        if (!api.registerApp(appId)) {
            Log.e(TAG, "微信API注册失败");
            ToastUtils.show(context, "微信API注册失败，请检查appId是否正确");
            return false;
        }
        
        // 4. 检查微信是否安装
        if (!api.isWXAppInstalled()) {
            Log.e(TAG, "微信未安装");
            ToastUtils.show(context, "请先安装微信客户端");
            return false;
        }
        
        // 5. 检查微信是否支持支付
        if (!api.isWXAppSupportAPI()) {
            Log.e(TAG, "微信版本不支持支付功能");
            ToastUtils.show(context, "微信版本过低，请升级微信");
            return false;
        }
        
        // 6. 打印请求参数（用于调试）
        logPayRequest(req);
        
        // 7. 发送请求
        boolean result = api.sendReq(req);
        if (!result) {
            Log.e(TAG, "发送支付请求失败");
            ToastUtils.show(context, "无法拉起微信支付，请检查参数");
        } else {
            Log.d(TAG, "支付请求已发送");
        }
        
        return result;
    }
    
    /**
     * 打印支付请求参数（用于调试）
     */
    private static void logPayRequest(PayReq req) {
        Log.d(TAG, "========== 微信支付参数 ==========");
        Log.d(TAG, "appId: " + req.appId);
        Log.d(TAG, "partnerId: " + req.partnerId);
        Log.d(TAG, "prepayId: " + req.prepayId);
        Log.d(TAG, "nonceStr: " + req.nonceStr);
        Log.d(TAG, "timeStamp: " + req.timeStamp);
        Log.d(TAG, "packageValue: " + req.packageValue);
        Log.d(TAG, "sign: " + req.sign);
        Log.d(TAG, "extData: " + req.extData);
        Log.d(TAG, "signType: " + req.signType);
        Log.d(TAG, "==================================");
    }
    
    /**
     * 创建PayReq对象（便捷方法）
     */
    public static PayReq createPayReq(String appId, String partnerId, String prepayId,
                                     String nonceStr, String timeStamp, String packageValue,
                                     String sign) {
        PayReq req = new PayReq();
        req.appId = appId;
        req.partnerId = partnerId;
        req.prepayId = prepayId;
        req.nonceStr = nonceStr;
        req.timeStamp = timeStamp;
        req.packageValue = packageValue;
        req.sign = sign;
        req.extData = "app data"; // optional
        return req;
    }
}
