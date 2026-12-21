# CodeDocSupport

Legacy Format: <jdoc://[at.compass[~fbgb].fbgb-webapp]/at.compass.fbgb.interceptor.easy.EasyServiceStatusInterceptorXXX> 
Does not offer highlighting, cross-referencing or refactoring support. 


Press Ctrl-<Minus> to fold a link:

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass>


Link patterns inside code fences are ignored:

```
<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass>
```

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.NotExistingSampleClass>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#CACHE_TIME_IN_MS>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#takeVarArgsArgument(java.lang.String...)>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#takeMapArgument(java.util.Map)>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#takeArrayArgument(java.lang.Integer[])>

<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#init()>

Method-Ref without brackets:
<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#init>

Method with generic argument:
<jdoc://com.grit.ideaplugins/jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass#takeGenericArgument(CS)>

Legacy Short Form (no groupId, only artifactId as first path segment):
<jdoc://jdoclink-sample/com.grit.ideaplugins.jdoclink.sample.SampleClass>

