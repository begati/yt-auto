# YT Auto

Run, implement, test and debug on the car emulator, not on a phone:

```bash
scripts/car-emulator.sh --install   # build + install debug, boot AVD, start head unit server, open the DHU
echo "tap 44 440" > /tmp/dhu.fifo    # drive the DHU (800x480): tap X Y, screenshot /path.png
```

After a change, prove it on the emulator before calling it done. Setup on a new machine: [docs/emulator.md](docs/emulator.md).
Use a real phone only for real-car checks (installs must go through KingInstaller; see README).
