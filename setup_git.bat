@echo off
git init
git add .
git commit -m "Initial commit"
git branch -M main
git remote add origin https://github.com/Phoenix05420/online-voting-system-using-java.git
git push -u origin main
