#!/usr/bin/env python3
""" br-program: بررسی اینکه تمام متدهای اندروید مورد اشارهٔ APK در فریمورک واقعی existтельность دارند.
   علت احتمالی NoSuchMethodError زمان اجرا را آشکار میکند. """
import os
import struct
import sys
import tempfile
import zipfile

APP = sys.argv[1] if len(sys.argv) > 1 else "output/LightRift-v1.0.0.apk"
FW = "/system/framework/framework.jar"


def uleb(data, pos):
    result = 0
    shift = 0
    while True:
        b = data[pos]
        pos += 1
        result |= (b & 0x7f) << shift
        if b < 0x80:
            return result, pos
        shift += 7


class Dex:
    def __init__(self, data):
        self.d = data
        u32 = lambda o: struct.unpack_from('<I', data, o)[0]
        self.string_size, self.string_off = u32(0x38), u32(0x3c)
        self.type_size, self.type_off = u32(0x40), u32(0x44)
        self.proto_size, self.proto_off = u32(0x48), u32(0x4c)
        self.method_size, self.method_off = u32(0x58), u32(0x5c)
        self.field_size, self.field_off = u32(0x50), u32(0x54)

    def string(self, idx):
        off = struct.unpack_from('<I', self.d, self.string_off + idx * 4)[0]
        n, p = uleb(self.d, off)
        return self.d[p:p + n].decode('utf-8', 'replace')

    def types(self):
        out = []
        for i in range(self.type_size):
            idx = struct.unpack_from('<I', self.d, self.type_off + i * 4)[0]
            out.append(self.string(idx))
        return out

    def proto_params(self, idx):
        off = struct.unpack_from('<I', self.d, self.proto_off + idx * 12 + 8)[0]
        if off == 0:
            return ()
        n = struct.unpack_from('<I', self.d, off)[0]
        return tuple(struct.unpack_from('<H', self.d, off + 4 + 2 * i)[0] for i in range(n))

    def proto_return(self, idx):
        return struct.unpack_from('<I', self.d, self.proto_off + idx * 12 + 4)[0]

    def methods(self):
        ts = self.types()
        out = []
        for i in range(self.method_size):
            c, p, name = struct.unpack_from('<HHI', self.d, self.method_off + i * 8)
            params = tuple(ts[x] for x in self.proto_params(p))
            ret = ts[self.proto_return(p)]
            name = self.string(name)
            out.append((ts[c] if c < len(ts) else '?', name, params, ret))
        return out

    def fields(self):
        ts = self.types()
        out = []
        for i in range(self.field_size):
            c, t, name = struct.unpack_from('<HHI', self.d, self.field_off + i * 8)
            out.append((ts[c] if c < len(ts) else '?', self.string(name),
                        ts[t] if t < len(ts) else '?'))
        return out


def scan_jar(path, result, fields=False):
    if not os.path.isfile(path):
        return
    with tempfile.TemporaryDirectory() as td:
        with zipfile.ZipFile(path) as z:
            for n in z.namelist():
                if n.startswith('classes') and n.endswith('.dex'):
                    p = os.path.join(td, n)
                    with open(p, 'wb') as f:
                        f.write(z.read(n))
                    with open(p, 'rb') as f:
                        dx = Dex(f.read())
                        for m in dx.methods():
                            if m[0].startswith('Landroid/'):
                                result.add(m)
                        if fields:
                            for fl in dx.fields():
                                if fl[0].startswith('Landroid/'):
                                    result.add(fl)


def framework_methods(fields=False):
    result = set()
    scan_jar(FW, result, fields)
    boot = os.environ.get('BOOTCLASSPATH', '')
    for p in boot.split(':'):
        if p:
            scan_jar(p, result, fields)
    return result


def app_methods(fields=False):
    with zipfile.ZipFile(APP) as z:
        dx = Dex(z.read('classes.dex'))
        return dx.fields() if fields else dx.methods()


def main():
    fw = framework_methods()
    missing = []
    for m in app_methods():
        if m[0].startswith('Landroid/') and m not in fw:
            missing.append(m)
    print("framework android methods:", len(fw))
    print("missing android method refs:", len(missing))
    for m in sorted(set(missing))[:80]:
        print("  ", m[0], m[1], m[2], '->', m[3])

    fwf = framework_methods(fields=True)
    missing_f = [x for x in app_methods(fields=True)
                 if x[0].startswith('Landroid/') and x not in fwf]
    print("framework android fields:", len(fwf))
    print("missing android field refs:", len(missing_f))
    for x in sorted(set(missing_f))[:40]:
        print("  ", x)
    return 1 if (missing or missing_f) else 0


if __name__ == '__main__':
    sys.exit(main())
