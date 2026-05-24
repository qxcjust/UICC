# GitHub Packages 发布问题解决指南

## 问题: 403 Forbidden 错误

当你尝试发布到GitHub Packages时遇到403错误,通常有以下几个原因:

## 解决方案

### 1. 检查Token权限

你的Personal Access Token需要以下权限:
- ✅ `write:packages` - 发布包
- ✅ `read:packages` - 读取包
- ✅ `repo` - 完整仓库访问(如果是私有仓库)

**重新生成Token步骤:**
1. 访问 https://github.com/settings/tokens
2. 点击 "Generate new token (classic)"
3. 选择以下权限:
   - [x] repo (全部子项)
   - [x] write:packages
   - [x] read:packages
   - [x] delete:packages (可选)
4. 生成并复制新token
5. 更新 `gradle.properties` 文件中的 `gpr.key`

### 2. 确认仓库可见性

确保你的仓库是**Public**或**Private**,而不是Internal。

访问: https://github.com/qxcjust/UICC/settings

### 3. 手动创建Package(可选)

有时候需要先手动初始化Package:
1. 访问 https://github.com/qxcjust/UICC/packages
2. 如果显示"No packages published",这是正常的
3. 首次成功发布后会自动创建

### 4. 使用GitHub Actions自动发布(推荐)

与其本地发布,不如使用GitHub Actions:

```bash
# 创建版本标签
git tag v1.0.0
git push origin v1.0.0
```

这会自动触发 `.github/workflows/build-publish.yml`,使用 `GITHUB_TOKEN` 进行发布,无需配置个人token。

### 5. 验证Token有效性

在命令行测试token:

```bash
curl -H "Authorization: token YOUR_TOKEN" https://api.github.com/user
```

应该返回你的用户信息。

### 6. 检查gradle.properties配置

确保文件格式正确:

```properties
gpr.user=qxcjust
gpr.key=ghp_xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
```

**注意:** token应该以 `ghp_` 或 `github_pat_` 开头。

## 推荐的发布流程

### 方式一: 使用GitHub Actions(最简单)

```bash
# 1. 确保代码已提交
git add .
git commit -m "Your changes"
git push origin main

# 2. 创建标签触发自动发布
git tag v1.0.0
git push origin v1.0.0
```

GitHub Actions会自动构建并发布到Packages。

### 方式二: 本地发布

1. 确保token有正确权限
2. 配置 `gradle.properties`:
   ```properties
   gpr.user=qxcjust
   gpr.key=YOUR_NEW_TOKEN
   ```
3. 运行发布命令:
   ```bash
   .\gradlew.bat :uicc-library:publish
   ```

## 常见问题

### Q: Token看起来正确但仍然403?
A: 可能是token过期或被撤销。重新生成一个新token。

### Q: 如何检查token是否有效?
A: 访问 https://github.com/settings/tokens 查看token状态。

### Q: 能否使用GITHUB_TOKEN代替个人token?
A: 可以!在GitHub Actions中使用 `${{ secrets.GITHUB_TOKEN }}` 即可,工作流已配置好。

### Q: 发布成功后在哪里查看包?
A: 访问 https://github.com/qxcjust/UICC/packages

## 快速修复步骤

1. **生成新token**:
   - 访问: https://github.com/settings/tokens/new
   - 权限: repo, write:packages, read:packages
   - 复制token

2. **更新配置**:
   ```properties
   # gradle.properties
   gpr.user=qxcjust
   gpr.key=新token
   ```

3. **重新发布**:
   ```bash
   .\gradlew.bat :uicc-library:publish
   ```

或者直接使用GitHub Actions(推荐):
```bash
git tag v1.0.0
git push origin v1.0.0
```
