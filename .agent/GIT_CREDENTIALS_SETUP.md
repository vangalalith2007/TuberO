# Git Credential Storage Guide for Windows

## Best Solution: Git Credential Manager (Recommended)

Git Credential Manager (GCM) is the best solution for Windows. It's likely already installed with Git for Windows.

### Check if GCM is Installed
```bash
git credential-manager --version
```

If installed, you'll see a version number. If not, download from: https://github.com/git-ecosystem/git-credential-manager/releases

### Configure Git to Use Credential Manager
```bash
git config --global credential.helper manager-core
```

**How it works:**
- First time you push, a Windows dialog will appear asking for GitHub credentials
- Enter your GitHub username and Personal Access Token (not password)
- Credentials are securely stored in Windows Credential Manager
- Never asked again on this machine

---

## Method 1: SSH Key (Best for Long-term)

This is the most secure and permanent solution.

### Step 1: Generate SSH Key
```bash
# Open PowerShell or Git Bash
ssh-keygen -t ed25519 -C "your_email@example.com"
```

Press Enter to accept default location: `C:\Users\YourUsername\.ssh\id_ed25519`

Press Enter twice for no passphrase (or set one for extra security)

### Step 2: Copy Public Key
```bash
# Display the public key
cat ~/.ssh/id_ed25519.pub
```

Or manually open: `C:\Users\tovjr\.ssh\id_ed25519.pub`

Copy the entire content (starts with `ssh-ed25519`)

### Step 3: Add to GitHub
1. Go to: https://github.com/settings/keys
2. Click **"New SSH key"**
3. Title: "Windows PC" (or any name)
4. Paste the public key
5. Click **"Add SSH key"**

### Step 4: Test Connection
```bash
ssh -T git@github.com
```

You should see: `Hi YourUsername! You've successfully authenticated...`

### Step 5: Ensure Remote Uses SSH
```bash
cd c:\Dec\Upanta
git remote set-url origin git@github.com:ToLegaSystems/upanta.git
```

### Step 6: Push (No Password Needed!)
```bash
git push -u origin master
```

**Advantages:**
- ✅ Never enter credentials again
- ✅ Most secure method
- ✅ Works across all Git operations
- ✅ No token expiration issues

---

## Method 2: Personal Access Token with Credential Storage

If you prefer HTTPS over SSH.

### Step 1: Generate Personal Access Token
1. Go to: https://github.com/settings/tokens
2. Click **"Generate new token (classic)"**
3. Name: "Upanta Development"
4. Expiration: Choose duration (or "No expiration" for convenience)
5. Select scopes: Check **`repo`** (full control of private repositories)
6. Click **"Generate token"**
7. **Copy the token immediately** (you won't see it again!)

### Step 2: Configure Git Credential Helper
```bash
# Store credentials permanently
git config --global credential.helper store
```

**Warning:** This stores credentials in plain text at `C:\Users\tovjr\.git-credentials`

**Better option (encrypted):**
```bash
# Use Windows Credential Manager (encrypted)
git config --global credential.helper wincred
```

### Step 3: Set Remote to HTTPS
```bash
cd c:\Dec\Upanta
git remote set-url origin https://github.com/ToLegaSystems/upanta.git
```

### Step 4: Push (Enter Credentials Once)
```bash
git push -u origin master
```

When prompted:
- **Username:** Your GitHub username
- **Password:** Paste the Personal Access Token (not your GitHub password)

Credentials are now stored - you won't be asked again!

---

## Method 3: GitHub CLI (Modern Approach)

GitHub's official CLI tool handles authentication automatically.

### Step 1: Install GitHub CLI
Download from: https://cli.github.com/

Or using winget:
```bash
winget install --id GitHub.cli
```

### Step 2: Authenticate
```bash
gh auth login
```

Follow the prompts:
1. Choose: **GitHub.com**
2. Choose: **HTTPS**
3. Authenticate: **Login with a web browser**
4. Copy the one-time code and press Enter
5. Browser opens - paste code and authorize

### Step 3: Configure Git
```bash
gh auth setup-git
```

### Step 4: Push (Automatically Authenticated!)
```bash
cd c:\Dec\Upanta
git push -u origin master
```

---

## Quick Setup Commands (Recommended Path)

### Option A: SSH Key (Most Secure)
```bash
# 1. Generate key
ssh-keygen -t ed25519 -C "your_email@example.com"

# 2. Display public key to copy
cat ~/.ssh/id_ed25519.pub

# 3. Add to GitHub (manual step via web)
# https://github.com/settings/keys

# 4. Test
ssh -T git@github.com

# 5. Set remote
cd c:\Dec\Upanta
git remote set-url origin git@github.com:ToLegaSystems/upanta.git

# 6. Push
git push -u origin master
```

### Option B: HTTPS with Credential Manager
```bash
# 1. Configure credential helper
git config --global credential.helper wincred

# 2. Set remote
cd c:\Dec\Upanta
git remote set-url origin https://github.com/ToLegaSystems/upanta.git

# 3. Push (enter token once)
git push -u origin master
# Username: your_github_username
# Password: your_personal_access_token
```

---

## Verify Current Configuration

```bash
# Check credential helper
git config --global credential.helper

# Check remote URL
cd c:\Dec\Upanta
git remote -v

# Check stored credentials (if using credential.helper store)
cat ~/.git-credentials
```

---

## Troubleshooting

### "Permission denied (publickey)"
- SSH key not added to GitHub
- Wrong remote URL (should be `git@github.com:...`)
- SSH agent not running

**Fix:**
```bash
# Start SSH agent
eval $(ssh-agent -s)
ssh-add ~/.ssh/id_ed25519
```

### "Authentication failed"
- Personal Access Token expired or incorrect
- Using GitHub password instead of token

**Fix:** Generate new token and try again

### Credentials Not Saving
```bash
# Check credential helper
git config --global credential.helper

# If empty, set it:
git config --global credential.helper wincred
```

---

## Security Best Practices

1. **Use SSH keys** for best security
2. **Set token expiration** if using Personal Access Tokens
3. **Use wincred** instead of `store` (encrypted vs plain text)
4. **Never commit** `.git-credentials` file
5. **Revoke old tokens** you're not using

---

## For Mac Migration

When you switch to Mac, you'll need to set up credentials again:

### SSH Key (Transfer)
You can copy your SSH key to Mac:
```bash
# On Windows, copy these files:
C:\Users\tovjr\.ssh\id_ed25519
C:\Users\tovjr\.ssh\id_ed25519.pub

# On Mac, place them in:
~/.ssh/id_ed25519
~/.ssh/id_ed25519.pub

# Set permissions on Mac:
chmod 600 ~/.ssh/id_ed25519
chmod 644 ~/.ssh/id_ed25519.pub
```

### Or Generate New Key on Mac
```bash
ssh-keygen -t ed25519 -C "your_email@example.com"
cat ~/.ssh/id_ed25519.pub
# Add to GitHub
```

---

## Recommended: SSH Key Setup

**I recommend SSH keys** because:
- ✅ Most secure
- ✅ No expiration
- ✅ Works everywhere (Windows, Mac, Linux)
- ✅ No password prompts ever
- ✅ Can use same key on multiple machines

Follow **Option A** in the Quick Setup Commands section above!
