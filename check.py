import math, datetime
from PIL import Image

for n in ["milky", "solar", "m31", "dipper", "orion", "queen", "luna"]:
    x = Image.open("res/drawable-nodpi/" + n + ".png")
    assert x.mode == "RGBA" and x.getextrema()[3] == (0, 255)

    print(n, x.size, round(x.getchannel("A").histogram()[0] / x.width / x.height, 3))


def phase(dt):
    d = (
        datetime.datetime.fromisoformat(dt) - datetime.datetime(2000, 1, 1, 12)
    ).total_seconds() / 86400
    D = 297.85019 + 12.19074912 * d
    M = 357.5291 + 0.98560028 * d
    L = 134.9634 + 13.06499295 * d
    sn = lambda x: math.sin(math.radians(x))
    a = (
        D
        + 6.289 * sn(L)
        - 2.014 * sn(M)
        + 1.274 * sn(2 * D - L)
        + 0.658 * sn(2 * D)
        + 0.214 * sn(2 * L)
    ) % 360
    return (1 - math.cos(math.radians(a))) / 2


assert phase("2024-04-08T18:00") < 0.005
assert phase("2024-03-25T07:00") > 0.995
print("OK")
