"""Usage: python3 perf/compare.py BEFORE_DIR gc-before.log AFTER_DIR gc-after.log"""
import csv, json, re, sys, datetime, pathlib, statistics
def measure(folder, log):
    path = pathlib.Path(folder)
    data = json.loads((path/'html/statistics.json').read_text())['Total']
    lo, hi = float('inf'), 0
    with (path/'run.jtl').open() as fp:
        for row in csv.DictReader(fp):
            start = int(row['timeStamp'])
            lo, hi = min(lo,start), max(hi,start+int(row['elapsed']))
    seconds = (hi-lo)/1000
    pauses = []
    with open(log) as fp:
        for line in fp:
            m = re.match(r'^\[([^\]]+)\].*?Pause (\w+).*? ([\d.]+)ms$', line.strip())
            if m and lo <= datetime.datetime.fromisoformat(m[1]).timestamp()*1000 <= hi:
                pauses.append((m[2],float(m[3])))
    ms = sum(t for _,t in pauses)
    return dict(requests=data['sampleCount'],errors=data['errorCount'],rps=data['throughput'],
        mean_ms=data['meanResTime'],p95_ms=data['pct2ResTime'],p99_ms=data['pct3ResTime'],
        elapsed_s=seconds,young=sum(k=='Young' for k,t in pauses),full=sum(k=='Full' for k,t in pauses),
        pauses_per_s=len(pauses)/seconds,pause_ms=ms,pause_pct=ms/(seconds*10),
        pause_ms_per_1000_requests=ms*1000/data['sampleCount'])
a,b=measure(*sys.argv[1:3]),measure(*sys.argv[3:5])
print('metric,before,after,change_pct')
for k,v in a.items():
    delta = f'{100*(b[k]/v-1):.2f}' if v else ''
    print(f'{k},{v:.4f},{b[k]:.4f},{delta}')
