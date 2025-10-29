package com.controller.lib.utils;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import com.controller.lib.liblog.Timber;
import java.io.ByteArrayInputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

/**
 * @author : GeRui
 * date   : 2025/8/25 17:26
 * desc   :
 * version: 1.0
 */
public class SystemSignatureChecker {

  /**
   * 判断指定包名的应用是否使用系统签名
   * @param context 上下文对象
   * @return true：系统签名应用；false：非系统签名应用
   */
  public static boolean isSystemSignedApp(Context context) {
    String packageName = context.getPackageName();
    Timber.d("Checking if app %s is system signed", packageName);
    try {
      PackageManager packageManager = context.getPackageManager();
      PackageInfo packageInfo;

      // 根据Android版本获取应用信息（包含签名）
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        packageInfo = packageManager.getPackageInfo(packageName,
            PackageManager.GET_SIGNING_CERTIFICATES);
        // 获取签名信息
        if (packageInfo.signingInfo == null) {
          return false;
        }
        Signature[] signatures = packageInfo.signingInfo.getSigningCertificateHistory();
        return checkSignatures(context, signatures);
      } else {
        // 旧版本API
        packageInfo = packageManager.getPackageInfo(packageName,
            PackageManager.GET_SIGNATURES);
        if (packageInfo.signatures == null || packageInfo.signatures.length == 0) {
          return false;
        }
        return checkSignatures(context, packageInfo.signatures);
      }
    } catch (PackageManager.NameNotFoundException e) {
      e.printStackTrace();
      return false;
    } catch (Exception e) {
      e.printStackTrace();
      return false;
    }
  }

  /**
   * 检查签名是否为系统签名
   */
  private static boolean checkSignatures(Context context, Signature[] signatures) {
    try {
      // 获取系统签名证书
      X509Certificate systemCert = getSystemCertificate(context);
      if (systemCert == null) {
        return false;
      }

      // 创建证书工厂
      CertificateFactory certFactory = CertificateFactory.getInstance("X.509");

      // 检查每个签名是否与系统签名一致
      for (Signature signature : signatures) {
        // 将签名转换为X509证书
        X509Certificate appCert = (X509Certificate) certFactory.generateCertificate(
            new ByteArrayInputStream(signature.toByteArray()));

        // 比较证书公钥是否一致
        if (systemCert.getPublicKey().equals(appCert.getPublicKey())) {
          return true;
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return false;
  }

  /**
   * 获取系统签名证书（通过系统框架资源）
   */
  private static X509Certificate getSystemCertificate(Context context) {
    try {
      // 获取系统框架的签名（使用系统级应用的包名）
      String systemPackage = "android"; // 系统框架包名
      PackageManager packageManager = context.getPackageManager();
      PackageInfo packageInfo;

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        packageInfo = packageManager.getPackageInfo(systemPackage,
            PackageManager.GET_SIGNING_CERTIFICATES);
        if (packageInfo.signingInfo == null) {
          return null;
        }
        Signature[] signatures = packageInfo.signingInfo.getSigningCertificateHistory();
        if (signatures == null || signatures.length == 0) {
          return null;
        }
        // 使用第一个签名
        Signature systemSignature = signatures[0];

        // 转换为X509证书
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        return (X509Certificate) certFactory.generateCertificate(
            new ByteArrayInputStream(systemSignature.toByteArray()));
      } else {
        packageInfo = packageManager.getPackageInfo(systemPackage,
            PackageManager.GET_SIGNATURES);
        if (packageInfo.signatures == null || packageInfo.signatures.length == 0) {
          return null;
        }
        Signature systemSignature = packageInfo.signatures[0];

        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        return (X509Certificate) certFactory.generateCertificate(
            new ByteArrayInputStream(systemSignature.toByteArray()));
      }
    } catch (Exception e) {
      e.printStackTrace();
      return null;
    }
  }

  /**
   * 判断当前应用是否为系统签名应用
   */
  public static boolean isCurrentAppSystemSigned(Context context) {
    return isSystemSignedApp(context);
  }
}

