# Mini Spire R8 / ProGuard Rules

# Preserve enum names used by JSON Save & Continue (valueOf / name)
-keepclassmembers enum com.example.afinal.domain.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep enum com.example.afinal.domain.engine.SessionPhase { *; }
-keep enum com.example.afinal.domain.engine.ActKey { *; }
-keep enum com.example.afinal.domain.map.NodeType { *; }
