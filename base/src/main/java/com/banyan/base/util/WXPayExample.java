package com.banyan.base.util;

import android.content.Context;

import com.tencent.mm.opensdk.modelpay.PayReq;

/**
 * 微信支付使用示例
 * 
 * 问题分析：
 * 1. prepayId 为 null 是导致无法拉起微信的主要原因
 * 2. 需要从服务器获取 prepayId（通过统一下单接口）
 * 3. 需要添加错误处理和参数验证
 */
public class WXPayExample {
    
    /**
     * 正确的微信支付调用方式
     */
    public static void payWithWX(Context context, String appId, 
                                 String partnerId, String prepayId,
                                 String nonceStr, String timeStamp,
                                 String packageValue, String sign) {
        
        // 方式一：使用工具类（推荐）
        PayReq req = WXPayUtil.createPayReq(appId, partnerId, prepayId, 
                                            nonceStr, timeStamp, packageValue, sign);
        
        // 发送请求（工具类会自动验证参数和检查微信安装状态）
        WXPayUtil.sendPayRequest(context, appId, req);
    }
    
    /**
     * 原始方式（需要自己处理错误）
     */
    public static void payWithWXOriginal(Context context, String appId,
                                        String partnerId, String prepayId,
                                        String nonceStr, String timeStamp,
                                        String packageValue, String sign) {
        
        // 1. 创建PayReq对象
        PayReq req = new PayReq();
        req.appId = appId;
        req.partnerId = partnerId;
        req.prepayId = prepayId;  // ⚠️ 这个不能为null！
        req.nonceStr = nonceStr;
        req.timeStamp = timeStamp;
        req.packageValue = packageValue;  // 应该是 "Sign=WXPay"
        req.sign = sign;
        req.extData = "app data"; // optional
        
        // 2. 验证参数
        String errorMsg = WXPayUtil.validatePayParams(req);
        if (errorMsg != null) {
            // 参数验证失败，处理错误
                    ToastUtils.show(context, errorMsg);
            return;
        }
        
        // 3. 创建API并注册
        com.tencent.mm.opensdk.openapi.IWXAPI api = 
            com.tencent.mm.opensdk.openapi.WXAPIFactory.createWXAPI(context, appId);
        
        if (!api.registerApp(appId)) {
            ToastUtils.show(context, "微信API注册失败");
            return;
        }
        
        // 4. 检查微信是否安装
        if (!api.isWXAppInstalled()) {
            ToastUtils.show(context, "请先安装微信客户端");
            return;
        }
        
        // 5. 检查微信是否支持支付
        if (!api.isWXAppSupportAPI()) {
            ToastUtils.show(context, "微信版本过低，请升级微信");
            return;
        }
        
        // 6. 发送请求
        boolean result = api.sendReq(req);
        if (!result) {
            ToastUtils.show(context, "无法拉起微信支付");
        }
    }
    
    /**
     * 从服务器获取支付参数后调用支付
     * 注意：prepayId必须从服务器获取，不能为null
     */
    public static void payFromServer(Context context, String appId, 
                                    Object wxPayBean) {
        // 假设wxPayBean是从服务器返回的支付参数对象
        // 你需要根据实际的数据结构来解析
        
        // 示例：从bean中获取参数
        /*
        PayReq req = new PayReq();
        req.appId = wxPayBean.getAppid();
        req.partnerId = wxPayBean.getPartnerid();
        req.prepayId = wxPayBean.getPrepayid();  // ⚠️ 确保这个不为null
        req.nonceStr = wxPayBean.getNoncestr();
        req.timeStamp = String.valueOf(wxPayBean.getTimestamp());
        req.packageValue = wxPayBean.getPackageX();  // 应该是 "Sign=WXPay"
        req.sign = wxPayBean.getSign();
        req.extData = "app data";
        
        // 使用工具类发送请求
        WXPayUtil.sendPayRequest(context, appId, req);
        */
    }
}
