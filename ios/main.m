#import <AVFAudio/AVFAudio.h>
#import <UIKit/UIKit.h>

#include <stdbool.h>

extern void musicat_ios_main(void);

int main(int argc, char *argv[]) {
    @autoreleasepool {
        musicat_ios_main();
    }
    return 0;
}

bool musicat_ios_configure_audio(void) {
    AVAudioSession *session = AVAudioSession.sharedInstance;
    NSError *error = nil;
    if (![session setCategory:AVAudioSessionCategoryPlayback
                        mode:AVAudioSessionModeDefault
                     options:0
                       error:&error]) {
        NSLog(@"Musicat: couldn't configure audio session: %@", error);
        return false;
    }
    if (![session setActive:YES error:&error]) {
        NSLog(@"Musicat: couldn't activate audio session: %@", error);
        return false;
    }
    return true;
}

bool musicat_ios_open_url(const char *raw_url) {
    if (raw_url == NULL) {
        return false;
    }
    NSString *string = [NSString stringWithUTF8String:raw_url];
    NSURL *url = string ? [NSURL URLWithString:string] : nil;
    if (url == nil) {
        return false;
    }
    dispatch_async(dispatch_get_main_queue(), ^{
        [UIApplication.sharedApplication openURL:url
                                         options:@{}
                               completionHandler:^(BOOL success) {
            if (!success) {
                NSLog(@"Musicat: couldn't open %@", url);
            }
        }];
    });
    return true;
}
