# DBeaver链接OceanBase-Oracle

> 2026-12-07 16:27:05

* 在DBeaver 24.0.0 版本默认提供的 OceanBase 驱动是连接 MySQL 的，想连Oracle模式需要新建一个驱动

## 下载OceanBase驱动

* 可以去官网下载[OceanBase 公有云版下载](https://www.oceanbase.com/softwarecenter-cloud)
* 选择jdbc的驱动程序，最后下载的文件是：`oceanbase-client-2.4.1.jar`

## DBeaver新建驱动

1. 在DBeaver的顶部菜单【数据库】下选择【驱动管理器】
2. 点击右边的【新建】按钮
3. 驱动类型选【Oracle】
4. 类名为`com.oceanbase.jdbc.Driver`（这个需要在【库】的tab页引入刚下载的驱动jar包）
5. URL模板为`jdbc:oceanbase://{host}:{port}[/{database}]`，默认端口按实际的来，比如`2883`
6. 驱动名称随便写，比如`OceanBase-Oracle`

## 新建连接

以这个连接为例子

> 数据库IP(oracle模式): 127.0.0.1
> 数据库名称：demo_srv#Demo_OB
> 数据库端口：2883
> 账号：demo_user_test2
> 密码：123456

1. 新建数据库连接，在数据库的选择弹窗中，先筛选左侧的【全部】，然后搜索刚新建的驱动名称
2. 主机填host地址，比如`127.0.0.1`，端口填实际端口比如`2883`
3. 数据库填账号名称，比如：`demo_user_test2`
4. 用户名的格式为【账号@数据库名称】，这里填：`demo_user_test2@demo_srv#Demo_OB`
5. 密码这些正常填就行