# Aspect Index: Show All

一个小型客户端 Mixin mod，让 **Aspect Recipe Index**（GTNH 整合包里的要素索引）的「包含该要素的物品」页面**显示所有物品，而不只是你已经扫描过的**。

> Minecraft 1.7.10 · Forge · Thaumcraft 4.2.3.5 · GTNH

## 它解决什么问题

在纯 Thaumcraft 4 里，`Aspect Recipe Index` 的「包含要素的物品」列表来自 `Thaumcraft.proxy.getScannedObjects()`，
也就是**只有你用奥术透镜扫描过的物品**才会出现在列表里。

这个 mod 把这个数据源整体换成 Thaumcraft 的**全局要素注册表** `ThaumcraftApi.objectTags`，
于是页面会列出所有注册过该要素的物品——没扫描过的一并显示，数量也直接取注册值。

对整合包玩家很实用：想知道「什么东西能烧出灵气」「哪个材料最富含某要素」时，不用先满世界扫描。

## 用法

1. 打开 NEI，搜索某个要素名（例如「灵气」/ Auram）。
2. 点击搜索结果里的六边形宝石，跳到要素页面。
3. 在该页面按 **U**（用法查询）或左键，进入「包含该要素的物品」列表。

列表按要素数量从多到少排列，图标右下角的数字就是该物品含有的要素点数。

## 原理

`Aspect Recipe Index` 内部有一个私有方法：

```java
// com.gtnewhorizons.aspectrecipeindex.nei.ItemsContainingAspectHandler
List<ItemStack> findContainingItemStacks(Aspect aspect)
```

本 mod 用一个 Mixin 在方法 HEAD 处取消原逻辑并直接返回自己的结果：

```java
@Inject(method = "findContainingItemStacks(Lthaumcraft/api/aspects/Aspect;)Ljava/util/List;",
        at = @At("HEAD"), cancellable = true, remap = false)
```

数据来自 `ThaumcraftApi.objectTags`，这是一个 `Map<List, AspectList>`，键为 `[Item, meta]`。
遍历时把每个 `AspectList` 中该要素的数量写进 `ItemStack.stackSize`，让 NEI 的图标角标显示点数，
再按数量倒序排序（与上游页面一致）。

结果按「要素 + 注册表大小」做了单条缓存，只在注册表规模变化时重建，避免每次翻页都全表扫描。

## 安装

1. 下载 `dist/aspectall-1.0.0.jar`（或自行构建）。
2. 丢进 `.minecraft/mods/`。
3. 需要同时安装 **UniMixins**（GTNH 默认自带）与 **Aspect Recipe Index**。

纯客户端 mod，`acceptableRemoteVersions = "*"`，服务端不需要安装，也不会影响进服。

## 构建

没有用 ForgeGradle，直接 `javac` + 桩类编译，方便快速迭代。

```bash
# 依赖（不随仓库分发）：forge.jar、tc.jar、unimixins.jar、ari.jar
# 放进 ./libs/，或用 LIBS=/path/to/libs 指定
LIBS=/path/to/libs bash build.sh
```

编译时用 `stubs/` 里手写的最小桩类代替 Minecraft 类，`--release 8` 保证字节码兼容 Java 8，
产物为 `aspectall-1.0.0.jar`。

## 已知限制

- 只读 `ThaumcraftApi.objectTags`，**通过 NBT 携带要素的物品**（例如某些模组的自定义容器/nbt 物品）不会出现在列表里。
- 使用通配 meta（32767）注册的条目会以 `meta 0` 的形式展示，只作为代表图标。
- 注册表里同一 `Item` 不同 meta 会各自成行，和上游页面行为一致。

## 兼容性

开发与测试环境：GT New Horizons 2.9.0 / Thaumcraft 4.2.3.5 / AspectRecipeIndex 1.1.7 / NEI 2.9.22-GTNH。

Mixin 目标是一个**自己实现、非 API 的私有方法**，如果 Aspect Recipe Index 重构了这个类或方法签名，
本 mod 会静默失效（日志里不会有异常）。升级 ARI 后如果列表又变回「只有扫描过的物品」，就是签名变了。

## License

MIT
