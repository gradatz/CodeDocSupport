# CodeDocSupport

This is a little plugin for the JetBrains IntelliJ IDE. It adds an action into the "Edit -> Copy Path/Reference"
popup to generate a Javadoc link from the current Java class (using a special `jdoc://` URL format).

This link can easily get embedded into Markdown documentation.

## How to install

Download the plugin from [JetBrains' Marketplace](https://plugins.jetbrains.com/plugin/28467-codedocsupport) or select it for installation
directly in IntelliJ:

1. Open the "Settings -> Plugins" page
2. On the "Marketplace" tab, search for "CodeDocSupport" and install it.

## How to use

To insert a Javadoc link into the Markdown documentation of your project:

1. Go to the Java class or method name you want to refer to.
2. From the menu, select "Edit -> Copy Path/Reference...".
3. The Copy Reference Popup will appear. There, a "JDoc" option will be available. 
4. Press this menu to copy the link to the selected class/method into the clipboard.
5. Go to the Markdown file where you want to insert the link and press Ctrl-V.

## Folding

Since the `jdoc://` links can become very long, the plugin will fold them by default into a much more compact text.
As always within JetBrains IDEs, you can unfold/fold again by pressing `Ctrl-<Keypad Plus>` or  `Ctrl-<Keypad Minus>` keys.

Unresolved classes and members in `jdoc://` links are highlighted as errors.

## Linking to Java source, refactoring support

The plugin provides full support for references from the Markdown to the original Java class or method, including rename-refactorings and changes in method signature (i.e. rename/change the jdoc-link as well).

It will highlight invalid links.

Also, it will mark legacy links and provide a quick-fix to convert them to the new format.


## Limitations

Classes which belong to another module than the Markdown where you want to put the reference, need to be declared as dependency in the project's
Maven `pom.xml` (either as direct `dependency` or in the `dependencyManagement` section of the parent POM).

Only classes which are part of the production code source can be referenced (that is, no test code).


## Link Samples

### Legacy format:

```
<jdoc://[group[<parent-artifact].artifact]/package.class#member>
```

Because this format does not parse into a valid AutoLink, supporting references and refactorings would not have been possible.
However, if you do not need refactoring support, you can leave existing links in the legacy format.

### New format:

```
<jdoc://group/parent-artifact/artifact/package.class#member>
```

