package com.masaratx.audit.util;

import lombok.extern.slf4j.Slf4j;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class to extract device information from User-Agent string
 */
@Slf4j
public class DeviceInfoExtractor {
    
    // Patterns for device detection
    private static final Pattern MOBILE_PATTERN = Pattern.compile(
            "(?i)(mobile|android|iphone|ipod|blackberry|opera mini|opera mobi|skyfire|maemo|windows phone|palm|iemobile|symbian|symbianos|fennec)"
    );
    
    private static final Pattern TABLET_PATTERN = Pattern.compile(
            "(?i)(tablet|ipad|playbook|silk|kindle|nexus 7|nexus 10|galaxy tab|surface)"
    );
    
    // Patterns for device name extraction
    private static final Pattern IPHONE_PATTERN = Pattern.compile("(?i)iphone(?:\\s+os\\s+[\\d_]+)?");
    private static final Pattern IPAD_PATTERN = Pattern.compile("(?i)ipad(?:[\\s;]|$)");
    private static final Pattern ANDROID_PATTERN = Pattern.compile("(?i)android[\\s/]([\\d.]+);\\s*([^;)]+)");
    private static final Pattern WINDOWS_PHONE_PATTERN = Pattern.compile("(?i)windows\\s+phone[\\s/]([\\d.]+);\\s*([^;)]+)");
    private static final Pattern MAC_PATTERN = Pattern.compile("(?i)macintosh|mac\\s+os\\s+x");
    private static final Pattern WINDOWS_PATTERN = Pattern.compile("(?i)windows[\\s/]([\\d.]+)");
    private static final Pattern LINUX_PATTERN = Pattern.compile("(?i)linux");
    private static final Pattern CHROME_PATTERN = Pattern.compile("(?i)chrome/([\\d.]+)");
    private static final Pattern FIREFOX_PATTERN = Pattern.compile("(?i)firefox/([\\d.]+)");
    private static final Pattern SAFARI_PATTERN = Pattern.compile("(?i)version/([\\d.]+).*safari");
    private static final Pattern EDGE_PATTERN = Pattern.compile("(?i)edg(?:e|a)/([\\d.]+)");
    private static final Pattern OPERA_PATTERN = Pattern.compile("(?i)opr/([\\d.]+)|opera/([\\d.]+)");
    
    /**
     * Extract device type from User-Agent
     * @param userAgent User-Agent string
     * @return Device type: MOBILE, TABLET, DESKTOP, or UNKNOWN
     */
    public static String extractDeviceType(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "UNKNOWN";
        }
        
        // Check for tablet first (tablets often contain mobile keywords)
        if (TABLET_PATTERN.matcher(userAgent).find()) {
            return "TABLET";
        }
        
        // Check for mobile
        if (MOBILE_PATTERN.matcher(userAgent).find()) {
            return "MOBILE";
        }
        
        // Default to desktop
        return "DESKTOP";
    }
    
    /**
     * Extract device name/model from User-Agent
     * @param userAgent User-Agent string
     * @return Device name or null if cannot be determined
     */
    public static String extractDeviceName(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return null;
        }
        
        try {
            // iPhone
            if (IPHONE_PATTERN.matcher(userAgent).find()) {
                return extractIphoneModel(userAgent);
            }
            
            // iPad
            if (IPAD_PATTERN.matcher(userAgent).find()) {
                return "iPad";
            }
            
            // Android devices
            Matcher androidMatcher = ANDROID_PATTERN.matcher(userAgent);
            if (androidMatcher.find()) {
                String deviceInfo = androidMatcher.group(2).trim();
                // Clean up device info
                deviceInfo = deviceInfo.replaceAll("\\s+", " ");
                // Extract model name (usually before build number)
                if (deviceInfo.contains("Build")) {
                    deviceInfo = deviceInfo.substring(0, deviceInfo.indexOf("Build")).trim();
                }
                return deviceInfo.isEmpty() ? "Android Device" : deviceInfo;
            }
            
            // Windows Phone
            Matcher wpMatcher = WINDOWS_PHONE_PATTERN.matcher(userAgent);
            if (wpMatcher.find()) {
                return "Windows Phone " + wpMatcher.group(1);
            }
            
            // Desktop browsers
            if (MAC_PATTERN.matcher(userAgent).find()) {
                return extractMacInfo(userAgent);
            }
            
            if (WINDOWS_PATTERN.matcher(userAgent).find()) {
                return extractWindowsInfo(userAgent);
            }
            
            if (LINUX_PATTERN.matcher(userAgent).find()) {
                return "Linux";
            }
            
            // Generic browser detection
            return extractBrowserInfo(userAgent);
            
        } catch (Exception e) {
            log.debug("Error extracting device name from User-Agent: {}", userAgent, e);
            return null;
        }
    }
    
    /**
     * Extract iPhone model from User-Agent
     */
    private static String extractIphoneModel(String userAgent) {
        // Try to extract iPhone model (e.g., iPhone14,2)
        Pattern iphoneModelPattern = Pattern.compile("(?i)iphone(?:\\s+os\\s+[\\d_]+)?;\\s*([^;)]+)");
        Matcher matcher = iphoneModelPattern.matcher(userAgent);
        if (matcher.find()) {
            String model = matcher.group(1).trim();
            // Clean up common patterns
            model = model.replaceAll("\\s+", " ");
            return model.isEmpty() ? "iPhone" : model;
        }
        return "iPhone";
    }
    
    /**
     * Extract Mac information
     */
    private static String extractMacInfo(String userAgent) {
        Pattern macVersionPattern = Pattern.compile("(?i)mac\\s+os\\s+x[\\s_]([\\d_]+)");
        Matcher matcher = macVersionPattern.matcher(userAgent);
        if (matcher.find()) {
            String version = matcher.group(1).replace("_", ".");
            return "Mac OS X " + version;
        }
        return "Mac";
    }
    
    /**
     * Extract Windows information
     */
    private static String extractWindowsInfo(String userAgent) {
        Matcher matcher = WINDOWS_PATTERN.matcher(userAgent);
        if (matcher.find()) {
            String version = matcher.group(1);
            // Map Windows versions
            switch (version) {
                case "10.0":
                    return "Windows 10";
                case "6.3":
                    return "Windows 8.1";
                case "6.2":
                    return "Windows 8";
                case "6.1":
                    return "Windows 7";
                default:
                    return "Windows " + version;
            }
        }
        return "Windows";
    }
    
    /**
     * Extract browser information
     */
    private static String extractBrowserInfo(String userAgent) {
        Matcher chromeMatcher = CHROME_PATTERN.matcher(userAgent);
        if (chromeMatcher.find()) {
            return "Chrome " + chromeMatcher.group(1);
        }
        
        Matcher firefoxMatcher = FIREFOX_PATTERN.matcher(userAgent);
        if (firefoxMatcher.find()) {
            return "Firefox " + firefoxMatcher.group(1);
        }
        
        Matcher safariMatcher = SAFARI_PATTERN.matcher(userAgent);
        if (safariMatcher.find()) {
            return "Safari " + safariMatcher.group(1);
        }
        
        Matcher edgeMatcher = EDGE_PATTERN.matcher(userAgent);
        if (edgeMatcher.find()) {
            return "Edge " + edgeMatcher.group(1);
        }
        
        Matcher operaMatcher = OPERA_PATTERN.matcher(userAgent);
        if (operaMatcher.find()) {
            String version = operaMatcher.group(1) != null ? operaMatcher.group(1) : operaMatcher.group(2);
            return "Opera " + version;
        }
        
        return "Unknown Browser";
    }
}

