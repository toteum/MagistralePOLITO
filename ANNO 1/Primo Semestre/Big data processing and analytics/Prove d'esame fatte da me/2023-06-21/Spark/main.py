import pyspark

from pyspark import SparkContext
from pyspark.sql import SparkSession

spark = SparkSession.builder.getOrCreate()
sc = spark.sparkContext

users_path = 'Users.txt'
meetings_path = 'Meetings.txt'
invitations_path = 'Invitations.txt'

users_rdd = sc.textFile(users_path)
meetings_rdd = sc.textFile(meetings_path)
invitations_rdd = sc.textFile(invitations_path)

output_path1 = '/output1'
output_path2 = '/output2'

# Part 1

business_users_rdd = users_rdd.filter(lambda l: l.split(",")[4]=='Business').map(lambda l: (l.split(",")[0], None))

def mapUidDuration(s):
    fields = s.split(",")
    uid = fields[4]
    duration = int(fields[3])
    
    return (uid, duration)

duration_rdd = meetings_rdd.map(mapUidDuration)



meeting_stats_rdd = duration_rdd.join(business_users_rdd).mapValues(lambda v: (v[0], v[0], v[0], 1))\
                                                        .reduceByKey(lambda t1, t2: (t1[0] if t1[0] < t2[0] else t2[0],\
                                                                                     t1[1] if t1[1] > t2[1] else t2[1],\
                                                                                     t1[2] + t2[2],\
                                                                                     t1[3] + t2[3]))

res1 = meeting_stats_rdd.mapValues(lambda t: (t[2]/t[3], t[1], t[0]))

res1.saveAsTextFile(output_path1)







# Part 2

def meetingUid(s):
    fields = s.split(",")
    MID = s[0]

    return (MID, 1)
    
count_invitations_rdd = invitations_rdd.map(meetingUid).reduceByKey(lambda t1, t2: t1[1] + t2[1])

def smallMediumLarge(s):

    totInvitations = s[1][0]

    if (totInvitations<5): 
        return (1, 0, 0) # Small meeting
    else:
        if (totInvitations>20):
            return (0, 0, 1) # Large meeting
        else:
            return (0, 1, 0) # Medium meeting



res2 = count_invitations_rdd.mapValues(smallMediumLarge).reduceByKey(lambda t1, t2: (t1[0] + t2[0], t1[1] + t2[1], t1[2] + t2[2] ))

res2.saveAsTextFile(output_path2)



